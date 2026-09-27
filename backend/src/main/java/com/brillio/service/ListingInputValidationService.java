package com.brillio.service;

import com.brillio.config.ListingSearchProperties;
import com.brillio.dto.ListingSearchCriteria;
import com.brillio.exception.InvalidListingSearchException;

import org.springframework.stereotype.Service;

@Service
public class ListingInputValidationService {
	private final ListingSearchProperties searchProperties;

	public ListingInputValidationService(ListingSearchProperties searchProperties) {
		this.searchProperties = searchProperties;
	}

	public void validate(ListingSearchCriteria criteria) {
		if (criteria.minPrice() != null && criteria.minPrice().signum() < 0
				|| criteria.maxPrice() != null && criteria.maxPrice().signum() < 0) {
			throw new InvalidListingSearchException("Prices cannot be negative.");
		}
		if (criteria.minPrice() != null && criteria.maxPrice() != null
				&& criteria.minPrice().compareTo(criteria.maxPrice()) > 0) {
			throw new InvalidListingSearchException("minPrice must be less than or equal to maxPrice.");
		}
		if (criteria.minBedrooms() != null && criteria.minBedrooms() < 0) {
			throw new InvalidListingSearchException("minBedrooms cannot be negative.");
		}
		if (criteria.targetBudget() == null || criteria.targetBudget().signum() <= 0) {
			throw new InvalidListingSearchException("targetBudget must be greater than zero.");
		}
		if (criteria.page() < 1) {
			throw new InvalidListingSearchException("page must be greater than or equal to 1.");
		}
		if (criteria.pageSize() < 1 || criteria.pageSize() > searchProperties.maxPageSize()) {
			throw new InvalidListingSearchException("pageSize must be between 1 and "
					+ searchProperties.maxPageSize() + ".");
		}
		if (criteria.sortBy() == null || criteria.sortDirection() == null) {
			throw new InvalidListingSearchException("sortBy and sortDirection are required.");
		}
	}
}