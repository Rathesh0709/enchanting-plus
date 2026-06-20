package com.enchantingplus.client;

import com.enchantingplus.EnchantingPlus;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * A compact icon button used inside the enchanting screen to trigger a reroll. It renders the
 * standard vanilla button background (so it matches the UI style and shows hover/disabled states)
 * with a refresh-arrows icon drawn on top instead of a text label.
 */
public class RerollButtonWidget extends ButtonWidget {

	private static final Identifier ICON = Identifier.of(EnchantingPlus.MOD_ID, "textures/gui/reroll.png");
	private static final int ICON_INSET = 2;

	public RerollButtonWidget(int x, int y, int size, Text tooltip, PressAction onPress) {
		super(x, y, size, size, Text.empty(), onPress, ButtonWidget.DEFAULT_NARRATION_SUPPLIER);
		setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(tooltip));
	}

	@Override
	public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
		// Draw the vanilla button background/hover/disabled state first (message is empty).
		super.renderWidget(context, mouseX, mouseY, delta);

		int drawSize = getWidth() - ICON_INSET * 2;
		context.drawTexture(ICON, getX() + ICON_INSET, getY() + ICON_INSET, drawSize, drawSize,
				0.0F, 0.0F, 16, 16, 16, 16);
		if (!this.active) {
			// Overlay a translucent grey to convey the disabled state on the icon too.
			context.fill(getX() + ICON_INSET, getY() + ICON_INSET,
					getX() + ICON_INSET + drawSize, getY() + ICON_INSET + drawSize, 0x80303030);
		}
	}
}
