package com.enchantingplus.client;

import com.enchantingplus.network.PreviewPayload;

/**
 * Client-side store for the most recent Lens preview pushed by the server. The enchanting screen
 * reads this when rendering the preview panel. Keyed by sync id so a stale preview from a previously
 * closed handler is never shown against a new one.
 */
public final class PreviewState {

	private PreviewState() {}

	private static volatile PreviewPayload current;

	public static void set(PreviewPayload payload) {
		current = payload;
	}

	public static void clear() {
		current = null;
	}

	/** Returns the preview for the given handler sync id, or null if none / stale. */
	public static PreviewPayload get(int syncId) {
		PreviewPayload c = current;
		return (c != null && c.syncId() == syncId) ? c : null;
	}
}
