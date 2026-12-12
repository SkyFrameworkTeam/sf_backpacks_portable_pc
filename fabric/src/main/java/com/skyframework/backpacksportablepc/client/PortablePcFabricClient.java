package com.skyframework.backpacksportablepc.client;

import com.skyframework.backpacksportablepc.PortablePcMod;
import com.skyframework.backpacksportablepc.pc.OpenPcPayload;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeGuiManager;

public class PortablePcFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		UpgradeGuiManager.registerTab(PortablePcMod.CONTAINER_TYPE, PortablePcUpgradeTab::new);
		KeyBindingHelper.registerKeyBinding(PortablePcKeys.OPEN_PC);
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> PortablePcKeys.tick(minecraft, () -> {
			// Servidor sin el mod: no se envía nada (evita que te desconecte).
			if (ClientPlayNetworking.canSend(OpenPcPayload.TYPE)) {
				ClientPlayNetworking.send(OpenPcPayload.INSTANCE);
			}
		}));
	}
}
