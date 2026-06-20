package com.enchantingplus.registry;

import com.enchantingplus.EnchantingPlus;
import com.mojang.serialization.Codec;
import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Custom {@link net.minecraft.component.DataComponentType data components} added by the mod.
 *
 * <p>{@link #CHARGES} stores how many enchants a Catalyst has left. Storing it as a data component
 * (rather than legacy NBT tags) means it serialises and syncs to the client automatically through the
 * registered codecs, so the tooltip and slot rendering stay correct in singleplayer and on dedicated
 * servers alike.
 */
public final class ModComponents {

	private ModComponents() {}

	/** Remaining enchant charges on a Catalyst. Absent == "full" (treated as the configured maximum). */
	public static final ComponentType<Integer> CHARGES = Registry.register(
			Registries.DATA_COMPONENT_TYPE,
			EnchantingPlus.id("charges"),
			ComponentType.<Integer>builder()
					.codec(Codec.INT)
					.packetCodec(PacketCodecs.VAR_INT)
					.build());

	/** Forces class-load so the static fields register. Called from the main entrypoint before items. */
	public static void register() {
		EnchantingPlus.LOGGER.debug("Registered data components.");
	}
}
