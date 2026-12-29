package com.novz1221.hiddenblock.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SectionVisibilityMathTest {
	@Test
	void fullConeKeepsSectionsBehindCamera() {
		assertFalse(SectionVisibilityMath.outsideCone(0, 0, -100, 0, 0, 1, 14, 360));
	}

	@Test
	void rejectsOnlySectionsFullyOutsideCone() {
		assertTrue(SectionVisibilityMath.outsideCone(0, 0, -100, 0, 0, 1, 14, 120));
		assertFalse(SectionVisibilityMath.outsideCone(0, 0, 100, 0, 0, 1, 14, 120));
		double angle = Math.toRadians(65);
		assertFalse(SectionVisibilityMath.outsideCone(100 * Math.sin(angle), 0,
				100 * Math.cos(angle), 0, 0, 1, 14, 120));
	}

	@Test
	void keepsCameraInsideBoundsAndInvalidDirection() {
		assertFalse(SectionVisibilityMath.outsideCone(0, 0, 0, 0, 0, 1, 14, 30));
		assertFalse(SectionVisibilityMath.outsideCone(0, 0, -10, 0, 0, 1, 14, 30));
		assertFalse(SectionVisibilityMath.outsideCone(0, 0, -100, 0, 0, 0, 14, 30));
	}

	@Test
	void normalizesDirectionAndKeepsBoundary() {
		assertFalse(SectionVisibilityMath.outsideCone(0, 0, 100, 0, 0, 2, 14, 30));
		double angle = Math.toRadians(60) + Math.asin(0.14);
		assertFalse(SectionVisibilityMath.outsideCone(100 * Math.sin(angle), 0,
				100 * Math.cos(angle), 0, 0, 1, 14, 120));
	}
}
