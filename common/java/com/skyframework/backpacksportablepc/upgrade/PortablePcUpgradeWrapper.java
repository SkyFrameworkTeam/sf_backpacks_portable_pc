package com.skyframework.backpacksportablepc.upgrade;

import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;

import java.util.function.Consumer;

/** Sin estado: la mejora solo "existe" en la mochila; PortablePc la busca con getTypeWrappers. */
public class PortablePcUpgradeWrapper extends UpgradeWrapperBase<PortablePcUpgradeWrapper, PortablePcUpgradeItem> {

	protected PortablePcUpgradeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
		super(storageWrapper, upgrade, upgradeSaveHandler);
	}
}
