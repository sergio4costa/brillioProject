package com.brillio.service;

import com.brillio.entity.Listing;
import com.brillio.exception.InvalidListingException;
import com.brillio.exception.ListingAlreadyExistsException;
import com.brillio.exception.ListingNotFoundException;
import com.brillio.repository.ListingRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class ListingService {
	private final ListingRepository listingRepository;

	public ListingService(ListingRepository listingRepository) {
		this.listingRepository = listingRepository;
	}

	public Listing create(Listing listing) {
		validateKey(listing);
		try {
			listingRepository.insert(listing);
			return listing;
		} catch (DataIntegrityViolationException exception) {
			throw new ListingAlreadyExistsException(
					"A listing already exists for source and id.", exception);
		}
	}

	public Listing findBySourceAndId(String source, String id) {
		return listingRepository.findBySourceAndId(source, id)
				.orElseThrow(() -> new ListingNotFoundException(
						"Listing not found for source '" + source + "' and id '" + id + "'."));
	}

	private void validateKey(Listing listing) {
		if (listing == null) {
			throw new InvalidListingException("Listing body is required.");
		}
		if (listing.source() == null || listing.source().isBlank()) {
			throw new InvalidListingException("source must not be blank.");
		}
		if (listing.id() == null || listing.id().isBlank()) {
			throw new InvalidListingException("id must not be blank.");
		}
	}
}