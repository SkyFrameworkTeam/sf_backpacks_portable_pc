package com.skyframework.backpacksportablepc.pc;

import com.skyframework.backpacksportablepc.PortablePcMod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Cliente → servidor: "he pulsado la tecla del PC portátil". Sin datos; el servidor lo comprueba todo. */
public record OpenPcPayload() implements CustomPacketPayload {

	public static final OpenPcPayload INSTANCE = new OpenPcPayload();
	public static final Type<OpenPcPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(PortablePcMod.MOD_ID, "open_pc"));
	public static final StreamCodec<RegistryFriendlyByteBuf, OpenPcPayload> CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
