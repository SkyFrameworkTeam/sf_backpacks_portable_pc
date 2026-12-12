package com.skyframework.backpacksportablepc.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.skyframework.backpacksportablepc.PortablePcMod;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Tecla "Abrir PC portátil". Sin asignar por defecto: en los modpacks de Cobblemon casi todas las letras están ya
 * ocupadas; se asigna en Opciones → Controles → Sophisticated Backpacks.
 */
public final class PortablePcKeys {

	public static final KeyMapping OPEN_PC = new KeyMapping("key." + PortablePcMod.MOD_ID + ".open_pc",
			InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), PortablePcMod.KEY_CATEGORY);

	private PortablePcKeys() {
	}

	/** Llamar al final de cada tick de cliente; sender envía OpenPcPayload al servidor. */
	public static void tick(Minecraft minecraft, Runnable sender) {
		while (OPEN_PC.consumeClick()) {
			if (minecraft.player != null && minecraft.screen == null) {
				sender.run();
			}
		}
	}
}
