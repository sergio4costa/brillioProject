package com.brillio.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListingSearchPropertiesTest {
	@Test
	void acceptsPositivePaginationAndValidWeights() {
		assertDoesNotThrow(() -> new ListingSearchProperties(100, 0.65, 0.35, 30));
	}

	@Test
	void rejectsNonPositiveMaximumPageSizeOrRecencyWindow() {
		assertThrows(IllegalArgumentException.class,
				() -> new ListingSearchProperties(0, 0.65, 0.35, 30));
		assertThrows(IllegalArgumentException.class,
				() -> new ListingSearchProperties(100, 0.65, 0.35, 0));
	}

	@Test
	void rejectsInvalidScoringWeights() {
		assertThrows(IllegalArgumentException.class,
				() -> new ListingSearchProperties(100, Double.NaN, 0.35, 30));
		assertThrows(IllegalArgumentException.class,
				() -> new ListingSearchProperties(100, Double.POSITIVE_INFINITY, 0.35, 30));
		assertThrows(IllegalArgumentException.class,
				() -> new ListingSearchProperties(100, Double.NEGATIVE_INFINITY, 0.35, 30));
		assertThrows(IllegalArgumentException.class,
				() -> new ListingSearchProperties(100, 0.65, Double.NaN, 30));
		assertThrows(IllegalArgumentException.class,
				() -> new ListingSearchProperties(100, 0.65, Double.POSITIVE_INFINITY, 30));
		assertThrows(IllegalArgumentException.class,
				() -> new ListingSearchProperties(100, 0.65, Double.NEGATIVE_INFINITY, 30));
		assertThrows(IllegalArgumentException.class,
				() -> new ListingSearchProperties(100, -0.1, 0.35, 30));
		assertThrows(IllegalArgumentException.class,
				() -> new ListingSearchProperties(100, 0.65, -0.1, 30));
		assertThrows(IllegalArgumentException.class,
				() -> new ListingSearchProperties(100, 0.0, 0.0, 30));
	}
}
