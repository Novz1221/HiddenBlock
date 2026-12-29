package com.novz1221.hiddenblock.client;

import java.util.function.IntPredicate;

/** Fail-open, bounded checks: every neighboring boundary must be proven sealed. */
public final class EnclosureCheckBudget {
	public static final int FACE_COUNT = 6;
	private int remaining;

	public EnclosureCheckBudget(int maximumChecks) {
		this.remaining = Math.max(0, maximumChecks);
	}

	public boolean isEnclosed(IntPredicate sealedNeighborBoundary) {
		if (this.remaining == 0) {
			return false;
		}
		this.remaining--;
		for (int face = 0; face < FACE_COUNT; face++) {
			if (!sealedNeighborBoundary.test(face)) {
				return false;
			}
		}
		return true;
	}
}
