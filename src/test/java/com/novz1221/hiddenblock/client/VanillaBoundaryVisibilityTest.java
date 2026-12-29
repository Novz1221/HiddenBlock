package com.novz1221.hiddenblock.client;

import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.client.renderer.chunk.VisibilitySet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Validates the vanilla self-face bit used as the enclosure certificate. */
class VanillaBoundaryVisibilityTest {
	@Test
	void emptySectionNeverCertifiesAnySealedBoundary() {
		VisibilitySet visibility = new VisGraph().resolve();
		for (Direction face : Direction.values()) {
			assertTrue(visibility.visibilityBetween(face, face));
		}
	}

	@Test
	void fullSectionCertifiesEveryBoundary() {
		VisibilitySet visibility = filledExcept(-1, -1, -1);
		for (Direction face : Direction.values()) {
			assertFalse(visibility.visibilityBetween(face, face));
		}
	}

	@Test
	void oneCellOpeningOnEachFaceIsDetected() {
		for (Direction face : Direction.values()) {
			int x = face == Direction.WEST ? 0 : face == Direction.EAST ? 15 : 8;
			int y = face == Direction.DOWN ? 0 : face == Direction.UP ? 15 : 8;
			int z = face == Direction.NORTH ? 0 : face == Direction.SOUTH ? 15 : 8;
			VisibilitySet visibility = filledExcept(x, y, z);
			assertTrue(visibility.visibilityBetween(face, face), face.toString());
		}
	}

	@Test
	void sealedInternalCavityDoesNotOpenBoundary() {
		VisibilitySet visibility = filledExcept(8, 8, 8);
		for (Direction face : Direction.values()) {
			assertFalse(visibility.visibilityBetween(face, face));
		}
	}

	@Test
	void singleCompleteWallSealsOnlyItsBoundary() {
		VisGraph graph = new VisGraph();
		for (int y = 0; y < 16; y++) {
			for (int z = 0; z < 16; z++) {
				graph.setOpaque(new BlockPos(0, y, z));
			}
		}
		VisibilitySet visibility = graph.resolve();
		for (Direction face : Direction.values()) {
			assertEquals(face != Direction.WEST, visibility.visibilityBetween(face, face));
		}
	}

	private static VisibilitySet filledExcept(int holeX, int holeY, int holeZ) {
		VisGraph graph = new VisGraph();
		for (int x = 0; x < 16; x++) {
			for (int y = 0; y < 16; y++) {
				for (int z = 0; z < 16; z++) {
					if (x != holeX || y != holeY || z != holeZ) {
						graph.setOpaque(new BlockPos(x, y, z));
					}
				}
			}
		}
		return graph.resolve();
	}
}
