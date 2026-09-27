package com.brillio.service;

import com.brillio.config.ListingSearchProperties;
import com.brillio.dto.ListingSearchCriteria;
import com.brillio.dto.ListingSearchPage;
import com.brillio.dto.ListingSortField;
import com.brillio.dto.SortDirection;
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
	void scoresRepositoryPageAndReturnsGlobalTotals() {
		Listing oldListing = listing("OLD", 500000, LocalDate.parse("2026-08-26"));
		ListingSearchCriteria criteria = criteria(2, 1);
		when(listingRepository.countCandidates(criteria)).thenReturn(2L);
		when(listingRepository.findPage(criteria)).thenReturn(List.of(oldListing));

		ListingSearchPage page = searchService.search(criteria);

		assertEquals(2, page.totalResults());
		assertEquals(2, page.totalPages());
		assertEquals("OLD", page.results().getFirst().listing().id());
		ListingSearchCriteria beyondLastPageCriteria = criteria(3, 1);
		when(listingRepository.countCandidates(beyondLastPageCriteria)).thenReturn(2L);
		when(listingRepository.findPage(beyondLastPageCriteria)).thenReturn(List.of());
		ListingSearchPage beyondLastPage = searchService.search(beyondLastPageCriteria);
		assertEquals(List.of(), beyondLastPage.results());
		assertEquals(2, beyondLastPage.totalResults());
	}

	@Test
	void preservesRepositoryOrderingWhileAddingRelevanceScores() {
		ListingSearchCriteria criteria = criteria(1, 10);
		when(listingRepository.countCandidates(criteria)).thenReturn(3L);
		when(listingRepository.findPage(criteria)).thenReturn(List.of(
				listing("B1", "MLS_B", 500000, LocalDate.parse("2026-09-25")),
				listing("Z1", "MLS_A", 500000, LocalDate.parse("2026-09-25")),
				listing("A1", "MLS_A", 500000, LocalDate.parse("2026-09-25"))));

		ListingSearchPage page = searchService.search(criteria);

		assertEquals(List.of("B1", "Z1", "A1"),
				page.results().stream().map(result -> result.listing().id()).toList());
	}

	@Test
	void rejectsInvalidCriteriaBeforeQueryingRepository() {
		ListingSearchCriteria criteria = new ListingSearchCriteria(
				null, null, null, null, null, null, 1, 10, ListingSortField.RELEVANCE, SortDirection.DESC);

		assertThrows(InvalidListingSearchException.class, () -> searchService.search(criteria));
		verify(listingRepository, never()).countCandidates(criteria);
		verify(listingRepository, never()).findPage(criteria);
	}

	private ListingSearchCriteria criteria(int page, int pageSize) {
		return new ListingSearchCriteria(null, null, null, null, null,
				new BigDecimal("500000"), page, pageSize, ListingSortField.RELEVANCE, SortDirection.DESC);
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
