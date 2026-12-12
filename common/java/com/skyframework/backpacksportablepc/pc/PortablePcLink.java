package com.skyframework.backpacksportablepc.pc;

import com.cobblemon.mod.common.api.storage.pc.PCStore;
import com.cobblemon.mod.common.api.storage.pc.link.PCLink;

import net.minecraft.server.level.ServerPlayer;

import java.util.function.Predicate;

/** Enlace al PC que Cobblemon consulta (isPermitted) antes de cada acción del jugador en la pantalla del PC. */
public class PortablePcLink extends PCLink {

	private final Predicate<ServerPlayer> stillAllowed;

	public PortablePcLink(PCStore pc, ServerPlayer player, Predicate<ServerPlayer> stillAllowed) {
		super(pc, player.getUUID());
		this.stillAllowed = stillAllowed;
	}

	@Override
	public boolean isPermitted(ServerPlayer player) {
		return player.getUUID().equals(getPlayerID()) && player.isAlive() && stillAllowed.test(player);
	}
}
