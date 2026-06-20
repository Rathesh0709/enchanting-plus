package com.enchantingplus.mixin.client;

import com.enchantingplus.client.PreviewPanel;
import com.enchantingplus.client.RerollButtonWidget;
import com.enchantingplus.config.EnchantingPlusConfig;
import com.enchantingplus.network.RerollPayload;
import com.enchantingplus.registry.ModItems;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.EnchantmentScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client-only additions to the vanilla enchanting screen:
 *
 * <ul>
 *   <li>The GUI is made {@value #EXTRA} px taller, with the player inventory (and its label) pushed
 *       down to open a clean band beneath the item/lapis slots. The vanilla background texture is
 *       redrawn as three slices (top, a stretched filler for the inserted band, bottom) so the panel
 *       still looks seamless.</li>
 *   <li>A vanilla-styled <b>Reroll</b> icon button placed in that new band, centred under the item
 *       and lapis slots. Clicking it asks the server to reroll; the server decides affordability and
 *       applies the change. The button auto-disables when the player can't afford the cost.</li>
 *   <li>The Enchantment Lens <b>preview panel</b>, drawn to the right of the GUI — only while a usable
 *       Lens is actually held in the offhand.</li>
 * </ul>
 *
 * <p>A client mixin is used (rather than a screen event) purely for convenient, direct access to the
 * inherited layout fields {@code x}/{@code y}/{@code backgroundWidth}/{@code backgroundHeight}.
 */
@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentScreenMixin extends HandledScreen<EnchantmentScreenHandler> {

	/** Extra vertical space inserted between the enchant area and the player inventory. */
	@Unique private static final int EXTRA = 18;
	/**
	 * Texture row at which the background is split. Must sit *below* the tan offer panel (which spans
	 * v≈13..71) so the inserted band doesn't duplicate it into a phantom 4th offer slot, and above the
	 * inventory slot graphics (which start ≈v83).
	 */
	@Unique private static final int SPLIT = 73;
	/** A plain-grey, full-width texture row (between the offer panel and the inventory) to fill the band. */
	@Unique private static final int BAND_SAMPLE_V = 78;
	/** Vanilla enchanting GUI content height. */
	@Unique private static final int BASE_HEIGHT = 166;

	private EnchantmentScreenMixin() {
		super(null, null, null); // never called; required by the compiler for the abstract supertype
	}

	@Unique private RerollButtonWidget enchantingplus$rerollButton;
	@Unique private boolean enchantingplus$slotsShifted;

	/**
	 * Enlarge the window before {@code super.init} centres it. Setting absolute values (rather than
	 * incrementing) keeps this idempotent across the re-inits that happen on window resize.
	 */
	@Inject(method = "init", at = @At("HEAD"))
	private void enchantingplus$enlarge(CallbackInfo ci) {
		this.backgroundHeight = BASE_HEIGHT + EXTRA;
		this.playerInventoryTitleY = (BASE_HEIGHT - 94) + EXTRA;
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void enchantingplus$addRerollButton(CallbackInfo ci) {
		// Push the player-inventory slots down to match the enlarged background. Guarded so the
		// persistent slot objects aren't shifted twice when init re-runs on resize.
		if (!this.enchantingplus$slotsShifted) {
			for (Slot slot : this.handler.slots) {
				if (slot.y >= SPLIT) { // item (y=47) and lapis (y=47) stay; inventory (y>=84) moves
					((SlotAccessor) slot).enchantingplus$setY(slot.y + EXTRA);
				}
			}
			this.enchantingplus$slotsShifted = true;
		}

		int cost = EnchantingPlusConfig.get().rerollCostLevels;
		// Centred under the item (15,47) and lapis (35,47) slots, inside the inserted band.
		int size = 14;
		int bx = this.x + 26;
		int by = this.y + SPLIT + (EXTRA - size) / 2;
		this.enchantingplus$rerollButton = new RerollButtonWidget(bx, by, size,
				Text.translatable("screen.enchantingplus.reroll.tooltip", cost),
				button -> ClientPlayNetworking.send(new RerollPayload(this.handler.syncId)));
		this.addDrawableChild(this.enchantingplus$rerollButton);
	}

	/**
	 * Redraw the vanilla background as three slices so the inserted band looks seamless: the enchant
	 * area on top, a stretched filler row for the band, then the player-inventory portion shifted down
	 * by {@link #EXTRA}. Everything else in {@code drawBackground} (book, offers) is positioned from
	 * the top of the GUI and is unaffected.
	 */
	@Redirect(method = "drawBackground",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIIIII)V"))
	private void enchantingplus$drawSplitBackground(DrawContext context, Identifier texture,
												   int x, int y, int u, int v, int width, int height) {
		// Top: enchant area (book, full offer panel, item/lapis slots).
		context.drawTexture(texture, x, y, 176, SPLIT, 0.0F, 0.0F, 176, SPLIT, 256, 256);
		// Band: stretch a plain-grey panel row (below the offer panel) to fill the inserted gap.
		context.drawTexture(texture, x, y + SPLIT, 176, EXTRA, 0.0F, (float) BAND_SAMPLE_V, 176, 1, 256, 256);
		// Bottom: player inventory + label area, shifted down by EXTRA.
		context.drawTexture(texture, x, y + SPLIT + EXTRA, 176, BASE_HEIGHT - SPLIT,
				0.0F, (float) SPLIT, 176, BASE_HEIGHT - SPLIT, 256, 256);
	}

	/** Keep the button enabled only when the player can actually pay (creative always can). */
	@Inject(method = "render", at = @At("HEAD"))
	private void enchantingplus$updateButtonState(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (this.enchantingplus$rerollButton == null) {
			return;
		}
		PlayerEntity player = MinecraftClient.getInstance().player;
		int cost = EnchantingPlusConfig.get().rerollCostLevels;
		boolean canAfford = player != null && (player.getAbilities().creativeMode || player.experienceLevel >= cost);
		this.enchantingplus$rerollButton.active = canAfford;
	}

	/**
	 * Draw the Lens preview panel — but only while the local player actually holds a usable Lens in the
	 * offhand. This client-side gate means the panel disappears the instant the Lens is removed (or
	 * worn out), without waiting for the server to push a fresh preview, and never appears when no Lens
	 * is held.
	 */
	@Inject(method = "render", at = @At("TAIL"))
	private void enchantingplus$renderPreview(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		PlayerEntity player = MinecraftClient.getInstance().player;
		if (player == null) {
			return;
		}
		ItemStack offhand = player.getOffHandStack();
		if (!offhand.isOf(ModItems.ENCHANTMENT_LENS) || offhand.getDamage() >= offhand.getMaxDamage()) {
			return; // no usable Lens in the offhand -> show nothing
		}
		PreviewPanel.render(context, (EnchantmentScreen) (Object) this, this.textRenderer,
				this.x, this.y, this.backgroundWidth, this.handler.syncId);
	}
}
