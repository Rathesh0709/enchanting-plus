package com.enchantingplus.config;

import com.enchantingplus.EnchantingPlus;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Holds every configurable value for the mod. The instance is loaded once on the
 * common (server-authoritative) side at mod init from {@code config/enchantingplus.json}
 * and written back out with defaults if the file is missing or partially populated.
 *
 * <p>All gameplay decisions (reroll cost, lens durability, luck boosts, brew durations)
 * read from the single {@link #get()} instance so values are never hardcoded at the call site.
 */
public class EnchantingPlusConfig {

	// ---- Feature 1: Reroll ----
	/** XP levels consumed per reroll of the enchanting table offers. */
	public int rerollCostLevels = 1;

	// ---- Feature 2: Enchantment Lens ----
	/** Maximum durability of a freshly crafted Enchantment Lens. */
	public int lensDurability = 250;
	/** Durability restored on an anvil per Amethyst Shard consumed. */
	public int lensRepairAmount = 25;

	// ---- Feature 3: Lucky Enchanter potion (durations in seconds) ----
	/** Duration of the brewed Lucky Enchanter potion. */
	public int brewDuration = 180;
	/** Duration of the redstone-extended ("long") Lucky Enchanter potion. */
	public int brewDurationLong = 480;

	/**
	 * Fractional boost applied to the effective enchanting <em>power</em> (the per-slot level fed into
	 * vanilla enchantment generation) for each Lucky Enchanter tier. A higher power naturally raises the
	 * odds of higher enchantment levels, extra enchantments, and stronger combinations — all through
	 * vanilla's own generation, so individual enchantments can never exceed their vanilla maximum. The
	 * effect modifies generation <em>before</em> enchantments are rolled; it never upgrades them after.
	 */
	public double luckyBoostLevel1 = 0.15; // Lucky Enchanter I  (amplifier 0)
	public double luckyBoostLevel2 = 0.30; // Lucky Enchanter II (amplifier 1)
	public double luckyBoostLevel3 = 0.50; // Lucky Enchanter III (amplifier 2+)

	/**
	 * Hard ceiling for the boosted enchanting power. Vanilla tables top out at 30, so we clamp here to
	 * keep results "vanilla-like" and ensure no enchantment is ever pushed past its vanilla cap.
	 */
	public int luckyMaxPower = 30;

	/** Maps a Lucky Enchanter effect amplifier (0/1/2) to its configured power boost. */
	public double boostForAmplifier(int amplifier) {
		return switch (amplifier) {
			case 0 -> luckyBoostLevel1;
			case 1 -> luckyBoostLevel2;
			default -> luckyBoostLevel3;
		};
	}

	// ---- Feature 4: Catalyst as reusable enchanting fuel ----
	/** Charges a freshly created Catalyst carries; one is spent per successful enchant, destroyed at 0. */
	public int catalystMaxCharges = 10;

	// ---- Feature 5: Focus Catalyst ----
	/** Master switch for the Focus Catalyst item, its recipe, and its enchanting-table behaviour. */
	public boolean focusCatalystEnabled = true;
	/**
	 * Enchanting power every offer is forced to while a Focus Catalyst fuels the table. 30 is the
	 * vanilla maximum-tier generation level; lowering it weakens the guarantee.
	 */
	public int focusCatalystLevel = 30;

	// ---- Feature 6: Ancient Catalyst ----
	/** Master switch for the Ancient Catalyst item, its loot injection, and its anvil behaviour. */
	public boolean ancientCatalystEnabled = true;
	/** Per-chest chance (0..1) for an Ancient Catalyst to be injected into eligible loot tables. */
	public double ancientCatalystLootChance = 0.05;

	// ---------------------------------------------------------------------------------------------

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static EnchantingPlusConfig INSTANCE;

	/** Returns the active config, loading it from disk on first access. */
	public static EnchantingPlusConfig get() {
		if (INSTANCE == null) {
			INSTANCE = load();
		}
		return INSTANCE;
	}

	private static Path configPath() {
		return FabricLoader.getInstance().getConfigDir().resolve(EnchantingPlus.MOD_ID + ".json");
	}

	/** Loads the config from disk, falling back to (and persisting) defaults on any error. */
	public static EnchantingPlusConfig load() {
		Path path = configPath();
		EnchantingPlusConfig config = new EnchantingPlusConfig();
		if (Files.exists(path)) {
			try {
				String json = Files.readString(path);
				EnchantingPlusConfig parsed = GSON.fromJson(json, EnchantingPlusConfig.class);
				if (parsed != null) {
					config = parsed;
				}
			} catch (Exception e) {
				EnchantingPlus.LOGGER.error("Failed to read {} config, using defaults.", EnchantingPlus.MOD_ID, e);
			}
		}
		// Always rewrite to backfill any missing keys with defaults and pretty-print.
		config.save();
		return config;
	}

	/** Writes the current values to disk. */
	public void save() {
		try {
			Files.writeString(configPath(), GSON.toJson(this));
		} catch (IOException e) {
			EnchantingPlus.LOGGER.error("Failed to write {} config.", EnchantingPlus.MOD_ID, e);
		}
	}
}
