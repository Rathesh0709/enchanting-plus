package com.enchantingplus.mixin;

import com.enchantingplus.access.FuelStorage;
import com.enchantingplus.access.RerollHandler;
import com.enchantingplus.config.EnchantingPlusConfig;
import com.enchantingplus.item.CatalystItem;
import com.enchantingplus.network.PreviewPayload;
import com.enchantingplus.registry.ModCriteria;
import com.enchantingplus.registry.ModEffects;
import com.enchantingplus.registry.ModItems;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-authoritative heart of the mod. This mixin:
 *
 * <ul>
 *   <li><b>Reroll</b> — {@link #enchantingplus$reroll} reseeds and regenerates the three offers for
 *       a fee, driven by the network receiver.</li>
 *   <li><b>Lucky Enchanter</b> — when the player has the effect, the per-slot enchanting power is
 *       nudged upward (and the displayed offer re-derived) so higher levels / more enchantments
 *       become more likely. Because vanilla generation enforces each enchantment's max level, the
 *       boost can never exceed vanilla caps.</li>
 *   <li><b>Enchantment Lens</b> — when a Lens is in the offhand, the full enchantment list for each
 *       offer is computed and pushed to the client for the preview panel, costing Lens durability.</li>
 * </ul>
 *
 * <p>All logic runs only for a {@link ServerPlayerEntity}, so there are no client-trust issues; the
 * client merely renders what the server sends.
 *
 * <p>Field/method names here follow Yarn 1.21.1. If a future mapping renames any {@code @Shadow}
 * member, only that declaration needs updating.
 */
@Mixin(net.minecraft.screen.EnchantmentScreenHandler.class)
public abstract class EnchantmentScreenHandlerMixin extends ScreenHandler implements RerollHandler {

	protected EnchantmentScreenHandlerMixin() {
		super(null, 0);
	}

	// ---- vanilla members we read/modify (Yarn 1.21.1) ----
	@Shadow @Final private Inventory inventory;
	@Shadow @Final private ScreenHandlerContext context;
	@Shadow @Final private Random random;
	@Shadow @Final private Property seed;
	@Shadow @Final public int[] enchantmentPower;
	@Shadow @Final public int[] enchantmentId;
	@Shadow @Final public int[] enchantmentLevel;

	/** Vanilla's own per-slot offer generator; shadowed so our preview/display match exactly. */
	@Shadow protected abstract List<EnchantmentLevelEntry> generateEnchantments(DynamicRegistryManager registryManager, ItemStack stack, int slot, int level);

	// ---- our state ----
	/** The owning player, captured at construction from the player inventory. */
	@Unique private PlayerEntity enchantingplus$player;
	/** Hash of the last revealed preview, so we only charge Lens durability when offers change. */
	@Unique private int enchantingplus$lastPreviewHash;

	/**
	 * Per-slot seed spread for Focus Catalyst offers. Vanilla seeds each slot with {@code seed + slot}
	 * (0/1/2), and those near-identical seeds make the level-30 rolls collapse to the same set for
	 * low-variety items like axes. Multiplying the slot by a large constant (Knuth's multiplicative
	 * hash) pushes the three seeds far apart, so each option rolls independently for every item — while
	 * staying deterministic, so the display, the Lens preview, and the applied result still agree.
	 */
	@Unique private static final int ENCHANTINGPLUS_FOCUS_SPREAD = 0x9E3779B9;

	/** True when the table is currently fuelled by an (enabled) Focus Catalyst. */
	@Unique
	private boolean enchantingplus$isFocusFuel() {
		return EnchantingPlusConfig.get().focusCatalystEnabled
				&& this.inventory.getStack(1).isOf(ModItems.FOCUS_CATALYST);
	}

	/** The seeding "slot" to feed vanilla's generator: spread apart under Focus Catalyst, vanilla otherwise. */
	@Unique
	private int enchantingplus$seedSlot(int slot) {
		return enchantingplus$isFocusFuel() ? (slot + 1) * ENCHANTINGPLUS_FOCUS_SPREAD : slot;
	}

	/**
	 * The enchanting table accepts Catalyst / Focus Catalyst in the lapis slot, but the client still
	 * grays offers out and reddens their tooltip when it thinks there isn't enough lapis. Reporting an
	 * ample count for those fuels makes every affordable offer render and read as enchantable. Real
	 * Lapis Lazuli is unaffected; actual consumption is handled in {@link #enchantingplus$consumeFuel}.
	 */
	@Inject(method = "getLapisCount", at = @At("HEAD"), cancellable = true)
	private void enchantingplus$fuelLapisCount(CallbackInfoReturnable<Integer> cir) {
		ItemStack fuel = this.inventory.getStack(1);
		if (fuel.isOf(ModItems.CATALYST) || fuel.isOf(ModItems.FOCUS_CATALYST)) {
			cir.setReturnValue(64);
		}
	}

	/**
	 * Captures the player from the player inventory passed to the constructor. Both the client (2-arg)
	 * and server (3-arg) constructors funnel through the canonical 3-arg constructor.
	 */
	@Inject(method = "<init>(ILnet/minecraft/entity/player/PlayerInventory;Lnet/minecraft/screen/ScreenHandlerContext;)V",
			at = @At("TAIL"))
	private void enchantingplus$capturePlayer(int syncId, PlayerInventory inventory, ScreenHandlerContext context, CallbackInfo ci) {
		this.enchantingplus$player = inventory.player;

		// Move any fuel the table is holding into the lapis slot on open (server-side only — the client
		// handler has an EMPTY context, so this no-ops there and the result syncs normally). Clearing the
		// block entity while in use means a second player opening the same table can't duplicate it; the
		// fuel is written back on close.
		if (inventory.player instanceof ServerPlayerEntity) {
			context.run((world, pos) -> {
				BlockEntity be = world.getBlockEntity(pos);
				if (be instanceof FuelStorage fuelStorage) {
					ItemStack stored = fuelStorage.enchantingplus$getStoredFuel();
					if (!stored.isEmpty()) {
						this.inventory.setStack(1, stored.copy());
						fuelStorage.enchantingplus$setStoredFuel(ItemStack.EMPTY);
					}
				}
			});
		}
	}

	/**
	 * On close, keep the fuel (Lapis / Catalyst / Focus Catalyst) in the table instead of letting
	 * vanilla return it to the player: stash slot 1 on the block entity, then clear it so the following
	 * {@code dropInventory} only hands back the item being enchanted. The enchanted item still returns
	 * to the player as normal.
	 */
	@Inject(method = "method_17412", at = @At("HEAD"))
	private void enchantingplus$persistFuelOnClose(PlayerEntity player, net.minecraft.world.World world,
			net.minecraft.util.math.BlockPos pos, CallbackInfo ci) {
		BlockEntity be = world.getBlockEntity(pos);
		if (be instanceof FuelStorage fuelStorage) {
			ItemStack fuel = this.inventory.getStack(1);
			fuelStorage.enchantingplus$setStoredFuel(fuel.isEmpty() ? ItemStack.EMPTY : fuel.copy());
			this.inventory.setStack(1, ItemStack.EMPTY);
		}
	}

	/**
	 * After vanilla regenerates offers (on open, item/lapis change, or reroll), apply the Lucky boost
	 * and compute the Lens preview. Runs server-side only.
	 */
	@Inject(method = "onContentChanged", at = @At("TAIL"))
	private void enchantingplus$afterContentChanged(Inventory inventory, CallbackInfo ci) {
		if (inventory != this.inventory) {
			return;
		}
		if (!(this.enchantingplus$player instanceof ServerPlayerEntity player)) {
			return; // server-authoritative; ignore the client copy of the handler
		}

		this.context.run((world, pos) -> {
			if (!(world instanceof ServerWorld serverWorld)) {
				return;
			}
			ItemStack stack = this.inventory.getStack(0);
			// Focus Catalyst forces every offer to maximum tier. Lucky Enchanter is applied earlier, as
			// part of vanilla generation itself (see enchantingplus$boostEnchantingPower), so there is no
			// post-generation step here.
			enchantingplus$applyFocusCatalyst(serverWorld, player, stack);
			enchantingplus$pushPreview(serverWorld, player, stack);
		});
	}

	/**
	 * <b>Lucky Enchanter — the core mechanic.</b> Multiplies the per-slot enchanting <em>power</em>
	 * (the 1–30 level vanilla feeds into enchantment selection) by the active tier's bonus, then clamps
	 * to {@link EnchantingPlusConfig#luckyMaxPower}. Because this runs <em>inside</em> vanilla's own
	 * generation pass — before any enchantment is rolled — the higher power flows naturally into level
	 * choice, the secondary-enchantment loop, and the displayed/applied/previewed offers alike. It can
	 * never exceed a vanilla cap (vanilla's own generation enforces each enchantment's max level) and
	 * never upgrades an enchantment after the fact.
	 *
	 * <p>Server-authoritative: this call only executes server-side (the client handler's context is
	 * empty, so the lambda never runs there), and the boosted offers sync to the client as normal.
	 */
	@Redirect(method = "method_17411",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/enchantment/EnchantmentHelper;calculateRequiredExperienceLevel(Lnet/minecraft/util/math/random/Random;IILnet/minecraft/item/ItemStack;)I"))
	private int enchantingplus$boostEnchantingPower(Random random, int slot, int power, ItemStack stack) {
		int base = EnchantmentHelper.calculateRequiredExperienceLevel(random, slot, power, stack);
		int amplifier = enchantingplus$luckAmplifier();
		if (amplifier < 0 || base <= 0) {
			return base;
		}
		EnchantingPlusConfig config = EnchantingPlusConfig.get();
		int boosted = (int) Math.round(base * (1.0 + config.boostForAmplifier(amplifier)));
		return Math.min(boosted, config.luckyMaxPower);
	}

	/** The active Lucky Enchanter amplifier (0/1/2) for the owning player, or -1 if the effect is absent. */
	@Unique
	private int enchantingplus$luckAmplifier() {
		if (!(this.enchantingplus$player instanceof ServerPlayerEntity serverPlayer)) {
			return -1;
		}
		StatusEffectInstance effect = serverPlayer.getStatusEffect(ModEffects.LUCKY_ENCHANTER);
		return effect == null ? -1 : effect.getAmplifier();
	}

	@Override
	public void enchantingplus$refreshOffers() {
		this.onContentChanged(this.inventory);
	}

	/**
	 * When a Focus Catalyst fuels the table, regenerate all three offers as if they were maximum-tier
	 * (config {@code focusCatalystLevel}, vanilla's level-30 logic) and re-derive the displayed primary
	 * and cost. This only guarantees the generation <em>level</em> — never which enchantments roll.
	 *
	 * <p>Re-derives the displayed primary so the table display, the Lens preview, and the eventual click
	 * all agree (they all read {@code enchantmentPower[slot]}).
	 */
	@Unique
	private void enchantingplus$applyFocusCatalyst(ServerWorld world, ServerPlayerEntity player, ItemStack stack) {
		EnchantingPlusConfig config = EnchantingPlusConfig.get();
		if (!config.focusCatalystEnabled || stack.isEmpty()) {
			return;
		}
		if (!this.inventory.getStack(1).isOf(ModItems.FOCUS_CATALYST)) {
			return;
		}
		int level = config.focusCatalystLevel;
		Registry<Enchantment> enchantments = world.getRegistryManager().get(RegistryKeys.ENCHANTMENT);
		for (int slot = 0; slot < 3; slot++) {
			List<EnchantmentLevelEntry> offers = enchantingplus$generate(world, stack, enchantingplus$seedSlot(slot), level);
			if (offers.isEmpty()) {
				// Nothing legal to add here (e.g. every roll already on the item or incompatible with it).
				// Clear the slot so it can't be clicked to spend a charge for no gain.
				this.enchantmentPower[slot] = 0;
				this.enchantmentId[slot] = -1;
				this.enchantmentLevel[slot] = -1;
				continue;
			}
			this.enchantmentPower[slot] = level;
			EnchantmentLevelEntry shown = offers.get(this.random.nextInt(offers.size()));
			this.enchantmentId[slot] = enchantments.getIndexedEntries().getRawId(shown.enchantment);
			this.enchantmentLevel[slot] = shown.level;
		}
		this.sendContentUpdates();
	}

	/**
	 * Computes the full enchantment list per offer and sends it to the client when a usable Lens is
	 * held in the offhand. A reveal costs one durability and fires the "Arcane Vision" advancement.
	 *
	 * <p>A Lens with no durability left does not work: the panel is cleared. Durability is consumed
	 * only when the revealed offers actually change (so idle re-syncs don't drain it), and the
	 * offhand slot is pushed to the client immediately so the durability bar updates live instead of
	 * only when the screen closes.
	 */
	@Unique
	private void enchantingplus$pushPreview(ServerWorld world, ServerPlayerEntity player, ItemStack stack) {
		ItemStack offhand = player.getOffHandStack();
		boolean usableLens = offhand.isOf(ModItems.ENCHANTMENT_LENS) && offhand.getDamage() < offhand.getMaxDamage();
		if (!usableLens || stack.isEmpty()) {
			// No usable lens (absent, or fully worn out) -> clear any panel on the client.
			ServerPlayNetworking.send(player, new PreviewPayload(this.syncId, List.of()));
			return;
		}

		List<PreviewPayload.SlotPreview> slots = new ArrayList<>(3);
		boolean anyOffer = false;
		for (int slot = 0; slot < 3; slot++) {
			List<PreviewPayload.Entry> entries = new ArrayList<>();
			if (this.enchantmentLevel[slot] > 0 && this.enchantmentPower[slot] > 0) {
				Registry<Enchantment> enchantments = world.getRegistryManager().get(RegistryKeys.ENCHANTMENT);
				for (EnchantmentLevelEntry e : enchantingplus$generate(world, stack, enchantingplus$seedSlot(slot), this.enchantmentPower[slot])) {
					String id = enchantments.getId(e.enchantment.value()).toString();
					entries.add(new PreviewPayload.Entry(id, e.level));
				}
				if (!entries.isEmpty()) {
					anyOffer = true;
				}
			}
			slots.add(new PreviewPayload.SlotPreview(entries));
		}

		ServerPlayNetworking.send(player, new PreviewPayload(this.syncId, slots));

		// Charge durability only when the revealed set is genuinely new, so repeated identical
		// content-change syncs don't drain the lens.
		int hash = slots.hashCode();
		if (anyOffer && hash != this.enchantingplus$lastPreviewHash) {
			this.enchantingplus$lastPreviewHash = hash;
			offhand.damage(1, player, EquipmentSlot.OFFHAND); // breaks the lens when it hits max damage
			enchantingplus$syncOffhand(player);
			ModCriteria.ARCANE_VISION.trigger(player);
		}
	}

	/** Pushes the current offhand stack straight to the client so the Lens durability updates live. */
	@Unique
	private void enchantingplus$syncOffhand(ServerPlayerEntity player) {
		player.networkHandler.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(
				ScreenHandlerSlotUpdateS2CPacket.UPDATE_PLAYER_INVENTORY_SYNC_ID, 0,
				PlayerInventory.OFF_HAND_SLOT, player.getOffHandStack()));
	}

	/**
	 * Delegates to vanilla's own private offer generator (shadowed) so our preview and re-derived
	 * display are byte-for-byte identical to what {@code onButtonClick} will actually apply — same
	 * per-slot seeding, same enchanting-table pool, same book "remove one" rule — then filters the
	 * result against the item's existing enchantments (see {@link #enchantingplus$filterCompatible}).
	 *
	 * For Lucky Enchanter tiers, generates multiple candidate rolls and picks the best to ensure
	 * higher tiers reliably outperform lower ones (more total enchantments, then higher max level).
	 */
	@Unique
	private List<EnchantmentLevelEntry> enchantingplus$generate(ServerWorld world, ItemStack stack, int slot, int power) {
		int amplifier = enchantingplus$luckAmplifier();
		if (amplifier < 0) {
			// No Lucky effect, single generation
			return enchantingplus$filterCompatible(stack, this.generateEnchantments(world.getRegistryManager(), stack, slot, power));
		}

		int trials = switch (amplifier) {
			case 0 -> 1;  // tier I: single roll
			case 1 -> 3;  // tier II: best of 3
			default -> 5; // tier III: best of 5
		};

		List<EnchantmentLevelEntry> best = new ArrayList<>();
		for (int t = 0; t < trials; t++) {
			// Reseed for each trial so each generates from a different RNG state
			long trialSeed = (long)this.seed.get() + (long)slot + (long)(t * 1000000);
			this.random.setSeed(trialSeed);

			List<EnchantmentLevelEntry> offers = this.generateEnchantments(world.getRegistryManager(), stack, slot, power);
			if (enchantingplus$isBetterOffer(offers, best)) {
				best = new ArrayList<>(offers);
			}
		}

		// Restore the original seed state so the next slot/generation uses the table's normal RNG
		this.random.setSeed((long)this.seed.get() + (long)slot);
		return enchantingplus$filterCompatible(stack, best);
	}

	/** True if offer-set A is better than B: more total enchantments, or same count but higher max level. */
	@Unique
	private boolean enchantingplus$isBetterOffer(List<EnchantmentLevelEntry> a, List<EnchantmentLevelEntry> b) {
		if (b.isEmpty()) return !a.isEmpty();
		if (a.isEmpty()) return false;

		int countA = a.size();
		int countB = b.size();
		if (countA != countB) return countA > countB;

		// Same count: max level is the tiebreaker
		int maxLevelA = a.stream().mapToInt(e -> e.level).max().orElse(0);
		int maxLevelB = b.stream().mapToInt(e -> e.level).max().orElse(0);
		return maxLevelA >= maxLevelB;
	}

	/**
	 * Drops any rolled enchantment that can't legally join the item's <em>existing</em> enchantments —
	 * the heart of the Focus Catalyst "augment an already-enchanted item" feature. An offer enchantment
	 * is removed if the item already has it (no downgrades/duplicates) or if it's incompatible with any
	 * enchantment already present (e.g. Smite onto a Sharpness sword). Compatible additions stay. For an
	 * un-enchanted item this is a no-op, so normal enchanting is completely unaffected. (Vanilla already
	 * guarantees the rolled set is internally compatible, so the survivors remain mutually valid.)
	 */
	@Unique
	private List<EnchantmentLevelEntry> enchantingplus$filterCompatible(ItemStack stack, List<EnchantmentLevelEntry> offers) {
		ItemEnchantmentsComponent existing = EnchantmentHelper.getEnchantments(stack);
		if (existing.isEmpty() || offers.isEmpty()) {
			return offers;
		}
		List<EnchantmentLevelEntry> result = new ArrayList<>(offers.size());
		for (EnchantmentLevelEntry offer : offers) {
			if (existing.getLevel(offer.enchantment) > 0) {
				continue; // already on the item — don't duplicate or downgrade it
			}
			boolean compatible = true;
			for (RegistryEntry<Enchantment> present : existing.getEnchantments()) {
				if (!Enchantment.canBeCombined(offer.enchantment, present)) {
					compatible = false;
					break;
				}
			}
			if (compatible) {
				result.add(offer);
			}
		}
		return result;
	}

	@Override
	public boolean enchantingplus$reroll(ServerPlayerEntity player) {
		EnchantingPlusConfig config = EnchantingPlusConfig.get();
		int cost = config.rerollCostLevels;
		boolean creative = player.getAbilities().creativeMode;

		if (!creative && player.experienceLevel < cost) {
			return false; // server-side guard: cannot afford
		}
		if (!creative && cost > 0) {
			player.addExperienceLevels(-cost);
		}

		// Fresh seed, persisted on the player too so closing/reopening can't revert a paid reroll.
		int newSeed = player.getRandom().nextInt();
		((PlayerEntityAccessor) player).enchantingplus$setEnchantmentTableSeed(newSeed);
		this.seed.set(newSeed);

		// Regenerate offers (this re-runs the Lucky boost + Lens preview via onContentChanged).
		this.onContentChanged(this.inventory);

		this.context.run((world, pos) -> world.playSound(null, pos,
				SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.BLOCKS, 1.0F,
				world.random.nextFloat() * 0.1F + 0.9F));

		ModCriteria.BETTER_ODDS.trigger(player);
		return true;
	}

	/**
	 * Catalyst and Focus Catalyst are single items but must satisfy the enchant for any offer slot, so
	 * we report an effectively-unlimited "lapis count" for them. Real Lapis Lazuli is unaffected, so the
	 * vanilla rule (need {@code id + 1} lapis) still applies to it. This only governs affordability; the
	 * actual amount consumed is decided in {@link #enchantingplus$consumeFuel}.
	 */
	@Redirect(method = "onButtonClick",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;getCount()I"))
	private int enchantingplus$fuelCount(ItemStack lapisStack) {
		if (lapisStack.isOf(ModItems.CATALYST) || lapisStack.isOf(ModItems.FOCUS_CATALYST)) {
			return Integer.MAX_VALUE;
		}
		return lapisStack.getCount();
	}

	/**
	 * Replaces vanilla's "consume {@code id + 1} lapis" step with the right rule for whatever fuel is in
	 * the slot: a Catalyst spends exactly one charge (and is destroyed when its last charge is used), a
	 * Focus Catalyst is consumed one item per enchant, and Lapis Lazuli falls through to vanilla. Runs
	 * inside vanilla's own enchant lambda, so it's covered by the same server-side, creative-aware path.
	 */
	@Redirect(method = "method_17410",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/item/ItemStack;decrementUnlessCreative(ILnet/minecraft/entity/LivingEntity;)V"))
	private void enchantingplus$consumeFuel(ItemStack fuel, int amount, LivingEntity entity) {
		boolean creative = entity instanceof PlayerEntity p && p.getAbilities().creativeMode;
		if (fuel.isOf(ModItems.CATALYST)) {
			if (!creative) {
				CatalystItem.consumeCharge(fuel);
			}
		} else if (fuel.isOf(ModItems.FOCUS_CATALYST)) {
			if (!creative) {
				fuel.decrement(1);
			}
		} else {
			fuel.decrementUnlessCreative(amount, entity); // vanilla lapis path
		}
	}

	/**
	 * Makes the enchant that actually happens identical to what the table and Lens preview showed:
	 * applies the Focus Catalyst seed spread (so the rolled set matches the spread-apart offers) and the
	 * same compatibility filter (so only enchantments legal alongside the item's existing ones are added,
	 * never an incompatible roll like Smite onto a Sharpness sword). Non-Focus enchants of un-enchanted
	 * items are unchanged: the seed slot passes through and the filter is a no-op.
	 */
	@Redirect(method = "method_17410",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/screen/EnchantmentScreenHandler;generateEnchantments(Lnet/minecraft/registry/DynamicRegistryManager;Lnet/minecraft/item/ItemStack;II)Ljava/util/List;"))
	private List<EnchantmentLevelEntry> enchantingplus$applyEnchantOffers(net.minecraft.screen.EnchantmentScreenHandler instance,
			DynamicRegistryManager registryManager, ItemStack stack, int slot, int level) {
		List<EnchantmentLevelEntry> offers = this.generateEnchantments(registryManager, stack, enchantingplus$seedSlot(slot), level);
		return enchantingplus$filterCompatible(stack, offers);
	}

	/** Fires the "Master Enchanter" advancement when a player enchants while Lucky Enchanter III is active. */
	@Inject(method = "onButtonClick", at = @At("RETURN"))
	private void enchantingplus$afterEnchant(PlayerEntity player, int id, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() || !(player instanceof ServerPlayerEntity serverPlayer)) {
			return;
		}
		StatusEffectInstance effect = serverPlayer.getStatusEffect(ModEffects.LUCKY_ENCHANTER);
		if (effect != null) {
			ModCriteria.MASTER_ENCHANTER.trigger(serverPlayer);
		}
	}
}
