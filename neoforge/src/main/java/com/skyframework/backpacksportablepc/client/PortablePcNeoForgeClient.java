package com.skyframework.backpacksportablepc.client;

import com.skyframework.backpacksportablepc.PortablePcMod;
import com.skyframework.backpacksportablepc.pc.OpenPcPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeGuiManager;

/** Solo se carga en el cliente (ver PortablePcNeoForge). */
public final class PortablePcNeoForgeClient {

	private PortablePcNeoForgeClient() {
	}

	public static void init(IEventBus modBus) {
		// Mismo evento en el que Sophisticated registra sus pestañas.
		modBus.addListener((RegisterMenuScreensEvent event) ->
				UpgradeGuiManager.registerTab(PortablePcMod.CONTAINER_TYPE, PortablePcUpgradeTab::new));
		modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(PortablePcKeys.OPEN_PC));
		NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
			Minecraft minecraft = Minecraft.getInstance();
			PortablePcKeys.tick(minecraft, () -> {
				ClientPacketListener connection = minecraft.getConnection();
				// Servidor sin el mod: no se envía nada (evita que te desconecte).
				if (connection != null && connection.hasChannel(OpenPcPayload.TYPE)) {
					PacketDistributor.sendToServer(OpenPcPayload.INSTANCE);
				}
			});
		});
	}
}
