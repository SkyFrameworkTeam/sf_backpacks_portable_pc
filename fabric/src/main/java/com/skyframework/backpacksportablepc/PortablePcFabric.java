package com.skyframework.backpacksportablepc;

import com.skyframework.backpacksportablepc.pc.OpenPcPayload;
import com.skyframework.backpacksportablepc.pc.PortablePc;
import com.skyframework.backpacksportablepc.upgrade.PortablePcUpgradeItem;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;

public class PortablePcFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		PortablePcMod.Config.load(FabricLoader.getInstance().getConfigDir());
		ServerLifecycleEvents.SERVER_STARTING.register(server -> PortablePcMod.Config.load(FabricLoader.getInstance().getConfigDir()));
		PortablePcMod.UPGRADE_ITEM = Registry.register(BuiltInRegistries.ITEM, PortablePcMod.UPGRADE_ID, new PortablePcUpgradeItem());
		UpgradeContainerRegistry.register(PortablePcMod.UPGRADE_ID, PortablePcMod.CONTAINER_TYPE);
		ItemGroupEvents.modifyEntriesEvent(PortablePcMod.BASE_TAB).register(entries ->
				entries.addAfter(BuiltInRegistries.ITEM.get(PortablePcMod.CREATIVE_ANCHOR), PortablePcMod.UPGRADE_ITEM));

		PayloadTypeRegistry.playC2S().register(OpenPcPayload.TYPE, OpenPcPayload.CODEC);
		// Fabric ya ejecuta los receptores de "play" en el hilo del servidor.
		ServerPlayNetworking.registerGlobalReceiver(OpenPcPayload.TYPE, (payload, context) -> PortablePc.openFromKey(context.player()));
	}
}
