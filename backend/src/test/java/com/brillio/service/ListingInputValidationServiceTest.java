package com.brillio.service;

import com.brillio.config.ListingSearchProperties;
import com.brillio.dto.ListingSearchCriteria;
import com.brillio.dto.ListingSortField;
import com.brillio.dto.SortDirection;
import com.brillio.exception.InvalidListingSearchException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListingInputValidationServiceTest {
	private ListingInputValidationService validationService;

	@BeforeEach
	void setUp() {
		validationService = new ListingInputValidationService(
				new ListingSearchProperties(25, 0.65, 0.35, 30));
	}

	@Test
	void acceptsAValidSearchRequest() {
		assertDoesNotThrow(() -> validationService.validate(criteria(
				new BigDecimal("300000"), new BigDecimal("600000"), 2,
				new BigDecimal("450000"), 1, 10)));
		assertDoesNotThrow(() -> validationService.validate(criteria(
				new BigDecimal("300000"), new BigDecimal("600000"), 0,
				new BigDecimal("450000"), 1, 25)));
		assertDoesNotThrow(() -> validationService.validate(criteria(
				new BigDecimal("300000"), null, 2, new BigDecimal("450000"), 1, 10)));
		assertDoesNotThrow(() -> validationService.validate(criteria(
				null, new BigDecimal("600000"), 2, new BigDecimal("450000"), 1, 10)));
	}

	@Test
	void rejectsMinimumPriceAboveMaximumPrice() {
		assertThrows(InvalidListingSearchException.class, () -> validationService.validate(criteria(
				new BigDecimal("600000"), new BigDecimal("300000"), 2,
				new BigDecimal("450000"), 1, 10)));
	}

	@Test
	void rejectsNegativePriceOrBedroomFilters() {
		assertThrows(InvalidListingSearchException.class, () -> validationService.validate(criteria(
				new BigDecimal("-1"), null, null, new BigDecimal("450000"), 1, 10)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validate(criteria(
				null, null, -1, new BigDecimal("450000"), 1, 10)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validate(criteria(
				null, new BigDecimal("-1"), null, new BigDecimal("450000"), 1, 10)));
	}

	@Test
	void rejectsNonPositiveBudgetAndPageNumber() {
		assertThrows(InvalidListingSearchException.class, () -> validationService.validate(criteria(
				null, null, null, BigDecimal.ZERO, 1, 10)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validate(criteria(
				null, null, null, new BigDecimal("450000"), 0, 10)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validate(criteria(
				null, null, null, null, 1, 10)));
	}

	@Test
	void rejectsPageSizesOutsideConfiguredBounds() {
		assertThrows(InvalidListingSearchException.class, () -> validationService.validate(criteria(
				null, null, null, new BigDecimal("450000"), 1, 0)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validate(criteria(
				null, null, null, new BigDecimal("450000"), 1, 26)));
	}

	@Test
	void rejectsMissingSortFieldOrDirection() {
		ListingSearchCriteria missingSortField = new ListingSearchCriteria(
				null, null, null, null, null, new BigDecimal("450000"), 1, 10,
				null, SortDirection.DESC);
		ListingSearchCriteria missingSortDirection = new ListingSearchCriteria(
				null, null, null, null, null, new BigDecimal("450000"), 1, 10,
				ListingSortField.RELEVANCE, null);

		assertThrows(InvalidListingSearchException.class, () -> validationService.validate(missingSortField));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validate(missingSortDirection));
	}

	private ListingSearchCriteria criteria(
			BigDecimal minPrice,
			BigDecimal maxPrice,
			Integer minBedrooms,
			BigDecimal targetBudget,
			int page,
			int pageSize) {
		return new ListingSearchCriteria(minPrice, maxPrice, minBedrooms, null, null, targetBudget,
				page, pageSize, ListingSortField.RELEVANCE, SortDirection.DESC);
	}
}
