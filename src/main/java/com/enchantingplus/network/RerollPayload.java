package com.enchantingplus.network;

import com.enchantingplus.EnchantingPlus;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

/**
 * Client -> Server request to reroll the enchantment offers in the currently open enchanting table.
 *
 * <p>Carries only the screen-handler sync id so the server can confirm the client is acting on the
 * handler it thinks it is. Everything else (XP check, cost, reseed) is decided server-side, so a
 * spoofed packet can never grant a free or invalid reroll.
 */
public record RerollPayload(int syncId) implements CustomPayload {

	public static final CustomPayload.Id<RerollPayload> ID =
			new CustomPayload.Id<>(EnchantingPlus.id("reroll"));

	public static final PacketCodec<PacketByteBuf, RerollPayload> CODEC = PacketCodec.of(
			(value, buf) -> buf.writeVarInt(value.syncId()),
			buf -> new RerollPayload(buf.readVarInt())
	);

	@Override
	public Id<RerollPayload> getId() {
		return ID;
	}
}
