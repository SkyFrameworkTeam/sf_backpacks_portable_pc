package com.skyframework.backpacksportablepc.upgrade;

import com.skyframework.backpacksportablepc.pc.PortablePc;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;

/** Sin ranuras: solo recibe el clic del botón "Abrir PC" de la pestaña. */
public class PortablePcUpgradeContainer extends UpgradeContainerBase<PortablePcUpgradeWrapper, PortablePcUpgradeContainer> {

	public static final String OPEN_PC = "openPc";

	public PortablePcUpgradeContainer(Player player, int upgradeContainerId, PortablePcUpgradeWrapper upgradeWrapper,
			UpgradeContainerType<PortablePcUpgradeWrapper, PortablePcUpgradeContainer> type) {
		super(player, upgradeContainerId, upgradeWrapper, type);
	}

	public void requestOpenPc() {
		sendBooleanToServer(OPEN_PC, true);
	}

	@Override
	public void handlePacket(CompoundTag data) {
		if (data.getBoolean(OPEN_PC) && player instanceof ServerPlayer serverPlayer) {
			// Se ejecuta en el hilo del servidor dentro del manejo del paquete de Sophisticated; el cierre del menú
			// de la mochila se aplaza un tick para no cerrarlo mientras Sophisticated aún lo está usando.
			serverPlayer.server.execute(() -> PortablePc.openFromGui(serverPlayer));
		}
	}
}
