package com.brillio.dto;

import java.math.BigDecimal;

public record ListingSearchCriteria(
		BigDecimal minPrice,
		BigDecimal maxPrice,
		Integer minBedrooms,
		String city,
		String keyword,
		BigDecimal targetBudget,
		int page,
		int pageSize,
		ListingSortField sortBy,
		SortDirection sortDirection
	) {
}