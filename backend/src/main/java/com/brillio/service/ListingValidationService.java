package com.brillio.service;

import com.brillio.config.ListingSearchProperties;
import com.brillio.dto.ListingCreateRequest;
import com.brillio.dto.ListingSearchCriteria;
import com.brillio.entity.Listing;
import com.brillio.exception.InvalidListingException;
import com.brillio.exception.InvalidListingSearchException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Set;
import java.util.function.Function;

@Service
public class ListingValidationService {
	private static final Set<String> VALID_STATUSES = Set.of("active", "pending", "sold");

	private final ListingSearchProperties searchProperties;

	public ListingValidationService(ListingSearchProperties searchProperties) {
		this.searchProperties = searchProperties;
	}

	public void validateSearchCriteria(ListingSearchCriteria criteria) {
		validateNonNegative(criteria.minPrice(), "Prices cannot be negative.", InvalidListingSearchException::new);
		validateNonNegative(criteria.maxPrice(), "Prices cannot be negative.", InvalidListingSearchException::new);

		if (criteria.minPrice() != null && criteria.maxPrice() != null
				&& criteria.minPrice().compareTo(criteria.maxPrice()) > 0) {
			throw new InvalidListingSearchException("minPrice must be less than or equal to maxPrice.");
		}
		validateNonNegative(criteria.minBedrooms(), "minBedrooms cannot be negative.",
				InvalidListingSearchException::new);
		
    if (criteria.targetBudget() == null || criteria.targetBudget().signum() <= 0) {
			throw new InvalidListingSearchException("targetBudget must be greater than zero.");
		}
		if (criteria.minPrice() != null && criteria.minPrice().compareTo(criteria.targetBudget()) > 0) {
			throw new InvalidListingSearchException("minPrice must not exceed targetBudget.");
		}
		if (criteria.maxPrice() != null && criteria.maxPrice().compareTo(criteria.targetBudget()) < 0) {
			throw new InvalidListingSearchException("maxPrice must not be less than targetBudget.");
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

	public void validateCreateRequest(ListingCreateRequest request) {
		if (request == null) {
			throw new InvalidListingException("Listing body is required.");
		}
		validateRequiredText(request.source(), "source", InvalidListingException::new);
		validateRequiredText(request.id(), "id", InvalidListingException::new);
		validateNonNegative(request.price(), "price cannot be negative.", InvalidListingException::new);
		validateNonNegative(request.bedrooms(), "bedrooms cannot be negative.", InvalidListingException::new);
		validateNonNegative(request.bathrooms(), "bathrooms cannot be negative.", InvalidListingException::new);
		validateNonNegative(request.sqft(), "sqft cannot be negative.", InvalidListingException::new);
    
		if (request.status() == null || !VALID_STATUSES.contains(request.status())) {
			throw new InvalidListingException("status must be active, pending, or sold.");
		}
	}

	public void validateSeedListings(Listing[] listings) {
		if (listings == null) {
			throw new IllegalStateException("Listing seed data must be a JSON array.");
		}
		for (Listing listing : listings) {
			if (listing == null || isMissing(listing.source()) || isMissing(listing.id())) {
				throw new IllegalStateException("Each listing seed must have a non-blank source and id.");
			}
		}
	}

	private void validateRequiredText(
			String value,
			String field,
			Function<String, RuntimeException> exceptionFactory) {
		if (isMissing(value)) {
			throw exceptionFactory.apply(field + " must not be blank.");
		}
	}

	private void validateNonNegative(
			BigDecimal value,
			String message,
			Function<String, RuntimeException> exceptionFactory) {
		if (value != null && value.signum() < 0) {
			throw exceptionFactory.apply(message);
		}
	}

	private void validateNonNegative(
			Integer value,
			String message,
			Function<String, RuntimeException> exceptionFactory) {
		if (value != null && value < 0) {
			throw exceptionFactory.apply(message);
		}
	}

	private void validateNonNegative(
			Double value,
			String message,
			Function<String, RuntimeException> exceptionFactory) {
		if (value != null && value < 0) {
			throw exceptionFactory.apply(message);
		}
	}

	private static boolean isMissing(String value) {
		return value == null || value.isBlank();
	}
}