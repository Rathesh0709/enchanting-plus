package com.enchantingplus.network;

import com.enchantingplus.EnchantingPlus;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

import java.util.ArrayList;
import java.util.List;

/**
 * Server -> Client full-enchantment preview for the three enchanting offers.
 *
 * <p>Computed server-side (only when the player holds an Enchantment Lens in the offhand) and pushed
 * to the client, which renders it as a side panel. Sending the resolved enchantment identifiers and
 * levels — rather than vanilla's single "primary" hint — is exactly what lets the Lens reveal the
 * complete outcome. Keeping the computation server-side means the client cannot fabricate previews.
 */
public record PreviewPayload(int syncId, List<SlotPreview> slots) implements CustomPayload {

	/** The full enchantment list for a single offer slot. Empty entries == no enchantments / no offer. */
	public record SlotPreview(List<Entry> entries) {}

	/** A single enchantment line: its registry id (e.g. "minecraft:sharpness") and rolled level. */
	public record Entry(String enchantmentId, int level) {}

	public static final CustomPayload.Id<PreviewPayload> ID =
			new CustomPayload.Id<>(EnchantingPlus.id("preview"));

	public static final PacketCodec<PacketByteBuf, PreviewPayload> CODEC = PacketCodec.of(
			PreviewPayload::write,
			PreviewPayload::read
	);

	private static void write(PreviewPayload payload, PacketByteBuf buf) {
		buf.writeVarInt(payload.syncId());
		buf.writeVarInt(payload.slots().size());
		for (SlotPreview slot : payload.slots()) {
			buf.writeVarInt(slot.entries().size());
			for (Entry entry : slot.entries()) {
				buf.writeString(entry.enchantmentId());
				buf.writeVarInt(entry.level());
			}
		}
	}

	private static PreviewPayload read(PacketByteBuf buf) {
		int syncId = buf.readVarInt();
		int slotCount = buf.readVarInt();
		List<SlotPreview> slots = new ArrayList<>(slotCount);
		for (int i = 0; i < slotCount; i++) {
			int entryCount = buf.readVarInt();
			List<Entry> entries = new ArrayList<>(entryCount);
			for (int j = 0; j < entryCount; j++) {
				String id = buf.readString();
				int level = buf.readVarInt();
				entries.add(new Entry(id, level));
			}
			slots.add(new SlotPreview(entries));
		}
		return new PreviewPayload(syncId, slots);
	}

	@Override
	public Id<PreviewPayload> getId() {
		return ID;
	}
}
