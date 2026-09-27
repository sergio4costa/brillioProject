package com.brillio.service;

import com.brillio.dto.ListingCreateRequest;
import com.brillio.dto.ListingResponse;
import com.brillio.entity.Listing;
import com.brillio.exception.InvalidListingException;
import com.brillio.exception.ListingAlreadyExistsException;
import com.brillio.exception.ListingNotFoundException;
import com.brillio.repository.ListingRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class ListingService {
	private static final Set<String> VALID_STATUSES = Set.of("active", "pending", "sold");

	private final ListingRepository listingRepository;

	public ListingService(ListingRepository listingRepository) {
		this.listingRepository = listingRepository;
	}

	public ListingResponse create(ListingCreateRequest request) {
		validate(request);
		Listing listing = toEntity(request);
		try {
			listingRepository.insert(listing);
			return ListingResponse.from(listing);
		} catch (DataIntegrityViolationException exception) {
			throw new ListingAlreadyExistsException(
					"A listing already exists for source and id.", exception);
		}
	}

	public ListingResponse findBySourceAndId(String source, String id) {
		return listingRepository.findBySourceAndId(source, id)
				.map(ListingResponse::from)
				.orElseThrow(() -> new ListingNotFoundException(
						"Listing not found for source '" + source + "' and id '" + id + "'."));
	}

	private void validate(ListingCreateRequest request) {
		if (request == null) {
			throw new InvalidListingException("Listing body is required.");
		}
		if (request.source() == null || request.source().isBlank()) {
			throw new InvalidListingException("source must not be blank.");
		}
		if (request.id() == null || request.id().isBlank()) {
			throw new InvalidListingException("id must not be blank.");
		}
		if (request.price() != null && request.price().signum() < 0) {
			throw new InvalidListingException("price cannot be negative.");
		}
		if (request.bedrooms() != null && request.bedrooms() < 0) {
			throw new InvalidListingException("bedrooms cannot be negative.");
		}
		if (request.bathrooms() != null && request.bathrooms() < 0) {
			throw new InvalidListingException("bathrooms cannot be negative.");
		}
		if (request.sqft() != null && request.sqft() < 0) {
			throw new InvalidListingException("sqft cannot be negative.");
		}
		if (request.status() == null || !VALID_STATUSES.contains(request.status())) {
			throw new InvalidListingException("status must be active, pending, or sold.");
		}
	}

	private Listing toEntity(ListingCreateRequest request) {
		return new Listing(
				request.id(), request.source(), request.address(), request.city(), request.state(), request.zip(),
				request.price(), request.bedrooms(), request.bathrooms(), request.sqft(), request.latitude(),
				request.longitude(), request.listedDate(), request.status(), request.description());
	}
}