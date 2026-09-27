package com.brillio.dto;

import java.math.BigDecimal;
import java.util.List;

public record ListingFilterOptions(
		List<String> cities,
		List<Integer> bedrooms,
		BigDecimal minPrice,
		BigDecimal maxPrice
) {
}