package com.brillio.dto;

import java.util.List;

public record ListingSearchPage(
		List<ListingSearchResult> results,
		int page,
		int pageSize,
		long totalResults,
		int totalPages
	) {
}