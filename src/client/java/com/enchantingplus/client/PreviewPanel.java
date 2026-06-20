package com.enchantingplus.client;

import com.enchantingplus.network.PreviewPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.EnchantmentScreen;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.Optional;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders the Enchantment Lens preview as a clean tooltip-style panel to the right of the enchanting
 * GUI. It deliberately draws <em>outside</em> the vanilla texture so it never clutters or overlaps
 * the original interface. Content is whatever the server most recently sent for this handler.
 */
public final class PreviewPanel {

	private PreviewPanel() {}

	private static final int PADDING = 6;
	private static final int LINE_HEIGHT = 10;
	private static final int GAP = 4; // gap between the GUI and the panel

	/**
	 * Draws the panel if a preview exists for this screen's handler.
	 *
	 * @param x left edge of the vanilla GUI background
	 * @param y top edge of the vanilla GUI background
	 * @param backgroundWidth width of the vanilla GUI background
	 */
	public static void render(DrawContext context, EnchantmentScreen screen, TextRenderer textRenderer,
							  int x, int y, int backgroundWidth, int syncId) {
		PreviewPayload preview = PreviewState.get(syncId);
		if (preview == null || preview.slots().isEmpty()) {
			// No preview, or the server's "no usable Lens / nothing to show" signal (empty slot list).
			return;
		}

		// Build the lines: a header, then per-slot enchantment lists.
		List<Text> lines = new ArrayList<>();
		lines.add(Text.translatable("screen.enchantingplus.preview.title").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD));

		boolean anything = false;
		for (int slot = 0; slot < preview.slots().size(); slot++) {
			List<PreviewPayload.Entry> entries = preview.slots().get(slot).entries();
			if (entries.isEmpty()) {
				continue;
			}
			anything = true;
			lines.add(Text.translatable("screen.enchantingplus.preview.slot", slot + 1).formatted(Formatting.GOLD));
			for (PreviewPayload.Entry entry : entries) {
				lines.add(Text.literal(" ").append(enchantingplus$describe(entry)));
			}
		}
		if (!anything) {
			lines.add(Text.translatable("screen.enchantingplus.preview.empty").formatted(Formatting.DARK_GRAY));
		}

		// Compute panel size from the widest line.
		int width = 0;
		for (Text line : lines) {
			width = Math.max(width, textRenderer.getWidth(line));
		}
		int panelWidth = width + PADDING * 2;
		int panelHeight = lines.size() * LINE_HEIGHT + PADDING * 2 - (LINE_HEIGHT - textRenderer.fontHeight);

		int panelX = x + backgroundWidth + GAP;
		int panelY = y;

		// Tooltip-style background (dark translucent fill + subtle purple border).
		context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xF0100010);
		context.fill(panelX, panelY, panelX + panelWidth, panelY + 1, 0x80A050C0);
		context.fill(panelX, panelY + panelHeight - 1, panelX + panelWidth, panelY + panelHeight, 0x80A050C0);
		context.fill(panelX, panelY, panelX + 1, panelY + panelHeight, 0x80A050C0);
		context.fill(panelX + panelWidth - 1, panelY, panelX + panelWidth, panelY + panelHeight, 0x80A050C0);

		int textX = panelX + PADDING;
		int textY = panelY + PADDING;
		for (Text line : lines) {
			context.drawTextWithShadow(textRenderer, line, textX, textY, 0xFFFFFFFF);
			textY += LINE_HEIGHT;
		}
	}

	/** Turns a wire entry (id + level) into a localized "Sharpness IV" style line. */
	private static MutableText enchantingplus$describe(PreviewPayload.Entry entry) {
		// Enchantment is a dynamic registry, so resolve it through the connected world's registry
		// manager (synced to the client) rather than the static Registries holder.
		Identifier id = Identifier.tryParse(entry.enchantmentId());
		MinecraftClient client = MinecraftClient.getInstance();
		if (id != null && client.world != null) {
			Registry<Enchantment> registry = client.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT);
			RegistryKey<Enchantment> key = RegistryKey.of(RegistryKeys.ENCHANTMENT, id);
			Optional<RegistryEntry.Reference<Enchantment>> ref = registry.getEntry(key);
			if (ref.isPresent()) {
				return Enchantment.getName(ref.get(), entry.level()).copy().formatted(Formatting.GRAY);
			}
		}
		// Fallback if the enchantment isn't present client-side for some reason.
		return Text.literal(entry.enchantmentId() + " " + entry.level()).formatted(Formatting.GRAY);
	}
}
