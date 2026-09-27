package com.brillio.service;

import com.brillio.config.ListingSearchProperties;
import com.brillio.dto.ListingCreateRequest;
import com.brillio.dto.ListingSearchCriteria;
import com.brillio.dto.ListingSortField;
import com.brillio.dto.SortDirection;
import com.brillio.entity.Listing;
import com.brillio.exception.InvalidListingException;
import com.brillio.exception.InvalidListingSearchException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListingValidationServiceTest {
	private ListingValidationService validationService;

	@BeforeEach
	void setUp() {
		validationService = new ListingValidationService(new ListingSearchProperties(25, 0.65, 0.35, 30));
	}

	@Test
	void acceptsValidSearchCriteriaWithOptionalFiltersPresentOrAbsent() {
		assertDoesNotThrow(() -> validationService.validateSearchCriteria(criteria(
				new BigDecimal("300000"), new BigDecimal("600000"), 2,
				new BigDecimal("450000"), 1, 10)));
		assertDoesNotThrow(() -> validationService.validateSearchCriteria(criteria(
				new BigDecimal("300000"), new BigDecimal("600000"), 0,
				new BigDecimal("450000"), 1, 25)));
		assertDoesNotThrow(() -> validationService.validateSearchCriteria(criteria(
				new BigDecimal("300000"), null, 2, new BigDecimal("450000"), 1, 10)));
		assertDoesNotThrow(() -> validationService.validateSearchCriteria(criteria(
				null, new BigDecimal("600000"), 2, new BigDecimal("450000"), 1, 10)));
	}

	@Test
	void rejectsInvalidSearchPricesAndBedrooms() {
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(criteria(
				new BigDecimal("-1"), null, null, new BigDecimal("450000"), 1, 10)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(criteria(
				null, new BigDecimal("-1"), null, new BigDecimal("450000"), 1, 10)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(criteria(
				null, null, -1, new BigDecimal("450000"), 1, 10)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(criteria(
				new BigDecimal("600000"), new BigDecimal("300000"), 2,
				new BigDecimal("450000"), 1, 10)));
	}

	@Test
	void requiresTargetBudgetToStayWithinProvidedPriceBounds() {
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(criteria(
				new BigDecimal("500001"), null, null, new BigDecimal("500000"), 1, 10)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(criteria(
				null, new BigDecimal("499999"), null, new BigDecimal("500000"), 1, 10)));
		assertDoesNotThrow(() -> validationService.validateSearchCriteria(criteria(
				new BigDecimal("500000"), new BigDecimal("500000"), null,
				new BigDecimal("500000"), 1, 10)));
		assertDoesNotThrow(() -> validationService.validateSearchCriteria(criteria(
				new BigDecimal("450000"), null, null, new BigDecimal("500000"), 1, 10)));
		assertDoesNotThrow(() -> validationService.validateSearchCriteria(criteria(
				null, new BigDecimal("550000"), null, new BigDecimal("500000"), 1, 10)));
	}

	@Test
	void rejectsInvalidSearchBudgetPageSizeAndSort() {
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(criteria(
				null, null, null, BigDecimal.ZERO, 1, 10)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(criteria(
				null, null, null, new BigDecimal("450000"), 0, 10)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(criteria(
				null, null, null, null, 1, 10)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(criteria(
				null, null, null, new BigDecimal("450000"), 1, 0)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(criteria(
				null, null, null, new BigDecimal("450000"), 1, 26)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(
				new ListingSearchCriteria(null, null, null, null, null, new BigDecimal("450000"), 1, 10,
						null, SortDirection.DESC)));
		assertThrows(InvalidListingSearchException.class, () -> validationService.validateSearchCriteria(
				new ListingSearchCriteria(null, null, null, null, null, new BigDecimal("450000"), 1, 10,
						ListingSortField.RELEVANCE, null)));
	}

	@Test
	void acceptsValidCreateRequestWithOptionalNumericValuesAbsent() {
		assertDoesNotThrow(() -> validationService.validateCreateRequest(request(
				"A1", "MLS_A", null, null, null, null, "active")));
		assertDoesNotThrow(() -> validationService.validateCreateRequest(request(
				"A2", "MLS_A", BigDecimal.ZERO, 0, 0.0, 0, "pending")));
		assertDoesNotThrow(() -> validationService.validateCreateRequest(request(
				"A3", "MLS_A", BigDecimal.ONE, 1, 1.0, 1, "sold")));
	}

	@Test
	void rejectsInvalidCreateBodyKeysAndNumericValues() {
		assertThrows(InvalidListingException.class, () -> validationService.validateCreateRequest(null));
		assertThrows(InvalidListingException.class, () -> validationService.validateCreateRequest(request(
				"A1", null, null, null, null, null, "active")));
		assertThrows(InvalidListingException.class, () -> validationService.validateCreateRequest(request(
				"A1", " ", null, null, null, null, "active")));
		assertThrows(InvalidListingException.class, () -> validationService.validateCreateRequest(request(
				null, "MLS_A", null, null, null, null, "active")));
		assertThrows(InvalidListingException.class, () -> validationService.validateCreateRequest(request(
				" ", "MLS_A", null, null, null, null, "active")));
		assertThrows(InvalidListingException.class, () -> validationService.validateCreateRequest(request(
				"A1", "MLS_A", new BigDecimal("-1"), null, null, null, "active")));
		assertThrows(InvalidListingException.class, () -> validationService.validateCreateRequest(request(
				"A1", "MLS_A", null, -1, null, null, "active")));
		assertThrows(InvalidListingException.class, () -> validationService.validateCreateRequest(request(
				"A1", "MLS_A", null, null, -1.0, null, "active")));
		assertThrows(InvalidListingException.class, () -> validationService.validateCreateRequest(request(
				"A1", "MLS_A", null, null, null, -1, "active")));
	}

	@Test
	void rejectsNullOrUnknownCreateStatus() {
		assertThrows(InvalidListingException.class, () -> validationService.validateCreateRequest(request(
				"A1", "MLS_A", null, null, null, null, null)));
		assertThrows(InvalidListingException.class, () -> validationService.validateCreateRequest(request(
				"A1", "MLS_A", null, null, null, null, "unknown")));
	}

	@Test
	void validatesSeedArrayAndEveryListingIdentity() {
		assertThrows(IllegalStateException.class, () -> validationService.validateSeedListings(null));
		assertDoesNotThrow(() -> validationService.validateSeedListings(new Listing[0]));
		assertThrows(IllegalStateException.class,
				() -> validationService.validateSeedListings(new Listing[]{null}));
		assertThrows(IllegalStateException.class, () -> validationService.validateSeedListings(new Listing[]{
				listing("A1", null)}));
		assertThrows(IllegalStateException.class, () -> validationService.validateSeedListings(new Listing[]{
				listing("A1", " ")}));
		assertThrows(IllegalStateException.class, () -> validationService.validateSeedListings(new Listing[]{
				listing(null, "MLS_A")}));
		assertThrows(IllegalStateException.class, () -> validationService.validateSeedListings(new Listing[]{
				listing(" ", "MLS_A")}));
		assertDoesNotThrow(() -> validationService.validateSeedListings(new Listing[]{
				listing("A1", "MLS_A")}));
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

	private ListingCreateRequest request(
			String id,
			String source,
			BigDecimal price,
			Integer bedrooms,
			Double bathrooms,
			Integer sqft,
			String status) {
		return new ListingCreateRequest(id, source, "1 Main St", "Vienna", "VA", "22180", price,
				bedrooms, bathrooms, sqft, 38.9, -77.2, LocalDate.parse("2026-09-25"), status, "Fenced yard");
	}

	private Listing listing(String id, String source) {
		return new Listing(id, source, "1 Main St", "Vienna", "VA", "22180", BigDecimal.valueOf(500000),
				3, 2.0, 1200, 38.9, -77.2, LocalDate.parse("2026-09-25"), "active", "Fenced yard");
	}
}