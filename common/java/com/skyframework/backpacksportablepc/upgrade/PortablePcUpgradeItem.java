package com.skyframework.backpacksportablepc.upgrade;

import net.minecraft.resources.ResourceLocation;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeItem.UpgradeConflictDefinition;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeGroup;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PortablePcUpgradeItem extends UpgradeItemBase<PortablePcUpgradeWrapper> {

	public static final UpgradeType<PortablePcUpgradeWrapper> TYPE = new UpgradeType<>(PortablePcUpgradeWrapper::new);

	/** Una por mochila, y solo en mochilas (no en cofres de Sophisticated Storage). */
	private static final IUpgradeCountLimitConfig LIMITS = new IUpgradeCountLimitConfig() {
		@Override
		public int getMaxUpgradesPerStorage(String storageType, @Nullable ResourceLocation upgradeRegistryName) {
			return "backpack".equals(storageType) ? 1 : 0;
		}

		@Override
		public int getMaxUpgradesInGroupPerStorage(String storageType, UpgradeGroup upgradeGroup) {
			return Integer.MAX_VALUE;
		}
	};

	public PortablePcUpgradeItem() {
		super(LIMITS);
	}

	@Override
	public UpgradeType<PortablePcUpgradeWrapper> getType() {
		return TYPE;
	}

	@Override
	public List<UpgradeConflictDefinition> getUpgradeConflicts() {
		return List.of();
	}
}
