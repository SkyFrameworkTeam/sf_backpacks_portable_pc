package com.skyframework.backpacksportablepc.client;

import com.skyframework.backpacksportablepc.PortablePcMod;
import com.skyframework.backpacksportablepc.upgrade.PortablePcUpgradeContainer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Dimension;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;

/** Pestaña "PC": un botón con el icono del PC de Cobblemon que lo abre. */
public class PortablePcUpgradeTab extends UpgradeSettingsTab<PortablePcUpgradeContainer> {

	private static final int BUTTON_W = 66;
	private static final int BUTTON_H = 20;

	public PortablePcUpgradeTab(PortablePcUpgradeContainer container, Position position, StorageScreenBase<?> screen) {
		super(container, position, screen,
				Component.translatable("gui." + PortablePcMod.MOD_ID + ".tab"),
				Component.translatable("gui." + PortablePcMod.MOD_ID + ".tab.tooltip"));
		openTabDimension = new Dimension(BUTTON_W + 6, 24 + BUTTON_H + 4);
		addHideableChild(new OpenPcButton(new Position(x + 3, y + 24), button -> container.requestOpenPc()));
	}

	@Override
	protected void moveSlotsToTab() {
	}

	private static final class OpenPcButton extends ButtonBase {
		private static final ResourceLocation SPRITE = ResourceLocation.withDefaultNamespace("widget/button");
		private static final ResourceLocation SPRITE_HOVER = ResourceLocation.withDefaultNamespace("widget/button_highlighted");
		private static final Component LABEL = Component.translatable("gui." + PortablePcMod.MOD_ID + ".open");

		private final ItemStack icon = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("cobblemon", "pc")));

		private OpenPcButton(Position position, java.util.function.IntConsumer onClick) {
			super(position, new Dimension(BUTTON_W, BUTTON_H), onClick);
		}

		@Override
		protected void renderBg(GuiGraphics graphics, Minecraft minecraft, int mouseX, int mouseY) {
			boolean hover = mouseX >= x && mouseX < x + getWidth() && mouseY >= y && mouseY < y + getHeight();
			graphics.blitSprite(hover ? SPRITE_HOVER : SPRITE, x, y, getWidth(), getHeight());
			graphics.renderItem(icon, x + 2, y + 2);
			graphics.drawString(minecraft.font, LABEL, x + 20, y + (getHeight() - 8) / 2, hover ? 0xFFFFA0 : 0xFFFFFF, true);
		}

		@Override
		protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		}

		@Override
		public void updateNarration(NarrationElementOutput output) {
			output.add(NarratedElementType.TITLE, LABEL);
		}
	}
}
