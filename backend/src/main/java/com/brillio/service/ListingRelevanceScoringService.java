package com.brillio.service;

import com.brillio.config.ListingSearchProperties;
import com.brillio.entity.Listing;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class ListingRelevanceScoringService {

	private final ListingSearchProperties searchProperties;
	private final Clock clock;

	public ListingRelevanceScoringService(ListingSearchProperties searchProperties, Clock clock) {
		this.searchProperties = searchProperties;
		this.clock = clock;
	}

	public double score(Listing listing, BigDecimal targetBudget) {

		// Calculate distance from budget score
		double budgetFit = listing.price() == null 
			? 0.0 
			: Math.max(
					0.0,
					1.0 - listing.price().subtract(targetBudget).abs().doubleValue() / targetBudget.doubleValue()
				);
	
		// Calculate recency score
		long ageDays = listing.listedDate() == null
			? Long.MAX_VALUE
			: Math.max(
				0, 
				ChronoUnit.DAYS.between(listing.listedDate(), LocalDate.now(clock))
			);

		double recency = ageDays == Long.MAX_VALUE
			? 0.0
			: Math.exp(-(double) ageDays / searchProperties.recencyWindowDays());
	
		double totalWeight = searchProperties.budgetWeight() + searchProperties.recencyWeight();

		return Math.round(
			10000 * (
				searchProperties.budgetWeight() * budgetFit + searchProperties.recencyWeight() * recency
			) / totalWeight
		) / 100.0;
	}
}
