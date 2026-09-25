package com.brillio.service;

import com.brillio.config.ListingSearchProperties;
import com.brillio.entity.Listing;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ListingRelevanceScoringServiceTest {
	private static final LocalDate CURRENT_DATE = LocalDate.parse("2026-09-25");
	private static final BigDecimal TARGET_BUDGET = new BigDecimal("500000");
	private final ListingRelevanceScoringService scoringService = new ListingRelevanceScoringService(
			new ListingSearchProperties(100, 0.65, 0.35, 30),
			Clock.fixed(Instant.parse("2026-09-25T00:00:00Z"), ZoneOffset.UTC));

	@Test
	void scoresExactBudgetAndCurrentDateAtOneHundred() {
		assertEquals(100.0, scoringService.score(listing(TARGET_BUDGET, CURRENT_DATE), TARGET_BUDGET));
	}

	@Test
	void scoresOldListingsWithExponentialRecencyDecay() {
		double score = scoringService.score(listing(TARGET_BUDGET, CURRENT_DATE.minusDays(30)), TARGET_BUDGET);
		assertEquals(77.88, score);
	}

	@Test
	void treatsFutureListingsAsCurrent() {
		assertEquals(100.0, scoringService.score(listing(TARGET_BUDGET, CURRENT_DATE.plusDays(3)), TARGET_BUDGET));
	}

	@Test
	void givesMissingPriceAndDateZeroContribution() {
		assertEquals(0.0, scoringService.score(listing(null, null), TARGET_BUDGET));
	}

	@Test
	void clampsVeryPoorBudgetFitAtZero() {
		assertEquals(35.0, scoringService.score(
				listing(new BigDecimal("1500000"), CURRENT_DATE), TARGET_BUDGET));
	}

	private Listing listing(BigDecimal price, LocalDate listedDate) {
		return new Listing("A1", "MLS_A", "1 Main St", "Vienna", "VA", "22180", price, 3,
				2.0, 1200, 38.9, -77.2, listedDate, "active", "Fenced yard");
	}
}
