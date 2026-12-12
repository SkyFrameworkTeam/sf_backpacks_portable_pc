package com.skyframework.backpacksportablepc.pc;

import com.cobblemon.mod.common.CobblemonSounds;
import com.cobblemon.mod.common.api.storage.pc.PCStore;
import com.cobblemon.mod.common.api.storage.pc.link.PCLinkManager;
import com.cobblemon.mod.common.net.messages.client.storage.pc.OpenPCPacket;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import com.skyframework.backpacksportablepc.PortablePcMod;
import com.skyframework.backpacksportablepc.upgrade.PortablePcUpgradeItem;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeWrapper;

import java.util.function.Predicate;

/**
 * Abre el PC de Cobblemon igual que su comando /pc (PCLink + OpenPCPacket + sonido), pero con un enlace propio que
 * Cobblemon vuelve a comprobar en CADA acción del PC: si dejas de llevar la mochila con la mejora (o te alejas de la
 * mochila colocada), el servidor rechaza los movimientos aunque la pantalla siga abierta.
 */
public final class PortablePc {

	private PortablePc() {
	}

	/** ¿Lleva el jugador (inventario, mano, armadura, Curios/Trinkets/Accessories) una mochila con la mejora activada? */
	public static boolean carriesUpgrade(ServerPlayer player) {
		boolean[] found = {false};
		PlayerInventoryProvider.get().runOnBackpacks(player, (stack, handlerName, identifier, slot) -> {
			if (hasEnabledUpgrade(stack)) {
				found[0] = true;
				return true;
			}
			return false;
		});
		return found[0];
	}

	private static boolean hasEnabledUpgrade(ItemStack backpack) {
		try {
			return BackpackWrapper.fromStack(backpack).getUpgradeHandler()
					.getTypeWrappers(PortablePcUpgradeItem.TYPE).stream().anyMatch(IUpgradeWrapper::isEnabled);
		} catch (RuntimeException e) {
			PortablePcMod.LOGGER.debug("No se pudo leer la mochila {}", backpack, e);
			return false;
		}
	}

	/** Tecla: solo si llevas la mochila encima. */
	public static void openFromKey(ServerPlayer player) {
		if (!carriesUpgrade(player)) {
			player.displayClientMessage(Component.translatable("message." + PortablePcMod.MOD_ID + ".no_upgrade"), true);
			return;
		}
		open(player, PortablePc::carriesUpgrade);
	}

	/** Botón de la pestaña: mochila encima, o colocada en el suelo (entonces se ancla a donde estás ahora). */
	public static void openFromGui(ServerPlayer player) {
		if (carriesUpgrade(player)) {
			open(player, PortablePc::carriesUpgrade);
			return;
		}
		PortablePcMod.Config config = PortablePcMod.Config.get();
		if (!config.allowFromPlacedBackpack) {
			player.displayClientMessage(Component.translatable("message." + PortablePcMod.MOD_ID + ".placed_disabled"), true);
			return;
		}
		ResourceKey<Level> dimension = player.level().dimension();
		Vec3 anchor = player.position();
		double rangeSqr = config.placedBackpackRange * config.placedBackpackRange;
		open(player, p -> p.level().dimension() == dimension && p.position().distanceToSqr(anchor) <= rangeSqr);
	}

	private static void open(ServerPlayer player, Predicate<ServerPlayer> stillAllowed) {
		if (!PortablePcMod.Config.get().allowInBattle && PlayerExtensionsKt.isInBattle(player)) {
			player.displayClientMessage(Component.translatable("message." + PortablePcMod.MOD_ID + ".in_battle"), true);
			return;
		}
		PCStore pc = PlayerExtensionsKt.pc(player);
		// Si viene de la pantalla de la mochila, se cierra primero (la del PC no es un menú de contenedor).
		if (player.containerMenu != player.inventoryMenu) {
			player.closeContainer();
		}
		PCLinkManager.INSTANCE.addLink(new PortablePcLink(pc, player, stillAllowed));
		new OpenPCPacket(pc).sendToPlayer(player);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), CobblemonSounds.PC_ON, SoundSource.BLOCKS, 0.5F, 1.0F);
	}
}
