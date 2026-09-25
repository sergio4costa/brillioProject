package com.brillio.service;

import com.brillio.config.ListingSearchProperties;
import com.brillio.dto.ListingSearchCriteria;
import com.brillio.dto.ListingSearchPage;
import com.brillio.entity.Listing;
import com.brillio.exception.InvalidListingSearchException;
import com.brillio.repository.ListingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListingSearchServiceTest {
	private ListingRepository listingRepository;
	private ListingSearchService searchService;

	@BeforeEach
	void setUp() {
		listingRepository = mock(ListingRepository.class);
		ListingSearchProperties properties = new ListingSearchProperties(100, 0.65, 0.35, 30);
		ListingInputValidationService validationService = new ListingInputValidationService(properties);
		ListingRelevanceScoringService scoringService = new ListingRelevanceScoringService(properties,
				Clock.fixed(Instant.parse("2026-09-25T00:00:00Z"), ZoneOffset.UTC));
		searchService = new ListingSearchService(listingRepository, validationService, scoringService);
	}

	@Test
	void ranksByBudgetAndRecencyAndReturnsRequestedPage() {
		Listing oldListing = listing("OLD", 500000, LocalDate.parse("2026-08-26"));
		Listing recentListing = listing("NEW", 500000, LocalDate.parse("2026-09-25"));
		ListingSearchCriteria criteria = criteria(2, 1);
		List<Listing> candidates = List.of(oldListing, recentListing);
		when(listingRepository.findCandidates(criteria)).thenReturn(candidates);

		ListingSearchPage page = searchService.search(criteria);

		assertEquals(2, page.totalResults());
		assertEquals(2, page.totalPages());
		assertEquals("OLD", page.results().getFirst().listing().id());
		ListingSearchCriteria beyondLastPageCriteria = criteria(3, 1);
		when(listingRepository.findCandidates(beyondLastPageCriteria)).thenReturn(candidates);
		ListingSearchPage beyondLastPage = searchService.search(beyondLastPageCriteria);
		assertEquals(List.of(), beyondLastPage.results());
		assertEquals(2, beyondLastPage.totalResults());
	}

	@Test
	void breaksEqualScoresBySourceThenId() {
		ListingSearchCriteria criteria = criteria(1, 10);
		when(listingRepository.findCandidates(criteria)).thenReturn(List.of(
				listing("B1", "MLS_B", 500000, LocalDate.parse("2026-09-25")),
				listing("Z1", "MLS_A", 500000, LocalDate.parse("2026-09-25")),
				listing("A1", "MLS_A", 500000, LocalDate.parse("2026-09-25"))));

		ListingSearchPage page = searchService.search(criteria);

		assertEquals(List.of("A1", "Z1", "B1"),
				page.results().stream().map(result -> result.listing().id()).toList());
	}

	@Test
	void rejectsInvalidCriteriaBeforeQueryingRepository() {
		ListingSearchCriteria criteria = new ListingSearchCriteria(
				null, null, null, null, null, null, 1, 10);

		assertThrows(InvalidListingSearchException.class, () -> searchService.search(criteria));
		verify(listingRepository, never()).findCandidates(criteria);
	}

	private ListingSearchCriteria criteria(int page, int pageSize) {
		return new ListingSearchCriteria(null, null, null, null, null,
				new BigDecimal("500000"), page, pageSize);
	}

	private Listing listing(String id, long price, LocalDate listedDate) {
		return listing(id, "MLS_A", price, listedDate);
	}

	private Listing listing(String id, String source, long price, LocalDate listedDate) {
		return new Listing(id, source, "1 Main St", "Vienna", "VA", "22180",
				BigDecimal.valueOf(price), 3, 2.0, 1200, 38.9, -77.2,
				listedDate, "active", "Fenced yard");
	}
}
