package com.novz1221.hiddenblock.client;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EnclosureCheckBudgetTest {
	@Test
	void requiresAllSixNeighborBoundaries() {
		AtomicInteger visits = new AtomicInteger();
		assertTrue(new EnclosureCheckBudget(1).isEnclosed(face -> {
			assertEquals(visits.getAndIncrement(), face);
			return true;
		}));
		assertEquals(6, visits.get());
	}

	@Test
	void anyOpenOrUnknownFaceKeepsSectionVisible() {
		for (int hole = 0; hole < 6; hole++) {
			final int openFace = hole;
			assertFalse(new EnclosureCheckBudget(1).isEnclosed(face -> face != openFace));
		}
	}

	@Test
	void noBudgetNeverQueriesOrHides() {
		for (int limit : new int[] {0, -1}) {
			assertFalse(new EnclosureCheckBudget(limit).isEnclosed(face -> {
				fail("Exhausted checks must not query terrain");
				return true;
			}));
		}
	}

	@Test
	void exhaustingBudgetKeepsRemainingCandidatesVisible() {
		EnclosureCheckBudget budget = new EnclosureCheckBudget(2);
		assertFalse(budget.isEnclosed(face -> false));
		assertTrue(budget.isEnclosed(face -> true));
		assertFalse(budget.isEnclosed(face -> {
			fail("No budget left");
			return true;
		}));
	}

	@Test
	void openingBoundaryIsNotCachedAcrossExtractions() {
		assertTrue(new EnclosureCheckBudget(1).isEnclosed(face -> true));
		assertFalse(new EnclosureCheckBudget(1).isEnclosed(face -> face != 2));
	}
}
