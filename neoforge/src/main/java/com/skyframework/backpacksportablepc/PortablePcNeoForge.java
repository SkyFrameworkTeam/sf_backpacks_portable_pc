package com.skyframework.backpacksportablepc;

import com.skyframework.backpacksportablepc.client.PortablePcNeoForgeClient;
import com.skyframework.backpacksportablepc.pc.OpenPcPayload;
import com.skyframework.backpacksportablepc.pc.PortablePc;
import com.skyframework.backpacksportablepc.upgrade.PortablePcUpgradeItem;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;

@Mod(PortablePcMod.MOD_ID)
public class PortablePcNeoForge {
	public PortablePcNeoForge(IEventBus modBus) {
		PortablePcMod.Config.load(FMLPaths.CONFIGDIR.get());
		NeoForge.EVENT_BUS.addListener((ServerStartingEvent event) -> PortablePcMod.Config.load(FMLPaths.CONFIGDIR.get()));
		modBus.addListener((RegisterEvent event) -> event.register(Registries.ITEM, helper -> {
			PortablePcMod.UPGRADE_ITEM = new PortablePcUpgradeItem();
			helper.register(PortablePcMod.UPGRADE_ID, PortablePcMod.UPGRADE_ITEM);
		}));
		modBus.addListener((FMLCommonSetupEvent event) ->
				event.enqueueWork(() -> UpgradeContainerRegistry.register(PortablePcMod.UPGRADE_ID, PortablePcMod.CONTAINER_TYPE)));
		modBus.addListener(PortablePcNeoForge::onBuildCreativeTabs);
		modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1").optional().playToServer(
				OpenPcPayload.TYPE, OpenPcPayload.CODEC,
				(payload, context) -> context.enqueueWork(() -> {
					if (context.player() instanceof ServerPlayer player) {
						PortablePc.openFromKey(player);
					}
				})));
		if (FMLEnvironment.dist == Dist.CLIENT) {
			PortablePcNeoForgeClient.init(modBus);
		}
	}

	private static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
		if (!event.getTabKey().equals(PortablePcMod.BASE_TAB)) {
			return;
		}
		Item anchorItem = BuiltInRegistries.ITEM.get(PortablePcMod.CREATIVE_ANCHOR);
		ItemStack anchor = event.getParentEntries().stream().filter(stack -> stack.is(anchorItem)).findFirst().orElse(null);
		ItemStack ours = new ItemStack(PortablePcMod.UPGRADE_ITEM);
		if (anchor != null) {
			event.insertAfter(anchor, ours, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		} else {
			event.accept(ours);
		}
	}
}
