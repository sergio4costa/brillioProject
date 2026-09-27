package com.brillio.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.listings.search")
public record ListingSearchProperties(
		int maxPageSize,
		double budgetWeight,
		double recencyWeight,
		long recencyWindowDays
	) {

	public ListingSearchProperties {

		if (maxPageSize < 1 || recencyWindowDays < 1) {
			throw new IllegalArgumentException("Maximum page size and recency window must be positive.");
		}
		
		if (!Double.isFinite(budgetWeight) || 
				!Double.isFinite(recencyWeight) || 
				budgetWeight < 0 || 
				recencyWeight < 0 || 
				budgetWeight + recencyWeight <= 0
			) {
			throw new IllegalArgumentException("Search weights must be finite, non-negative, and not both zero.");
		}
	}
}