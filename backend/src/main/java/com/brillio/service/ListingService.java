package com.brillio.service;

import com.brillio.dto.ListingCreateRequest;
import com.brillio.dto.ListingResponse;
import com.brillio.entity.Listing;
import com.brillio.exception.ListingAlreadyExistsException;
import com.brillio.exception.ListingNotFoundException;
import com.brillio.repository.ListingRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class ListingService {
	private final ListingRepository listingRepository;
	private final ListingValidationService validationService;

	public ListingService(ListingRepository listingRepository, ListingValidationService validationService) {
		this.listingRepository = listingRepository;
		this.validationService = validationService;
	}

	public ListingResponse create(ListingCreateRequest request) {
		validationService.validateCreateRequest(request);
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

	private Listing toEntity(ListingCreateRequest request) {
		return new Listing(
				request.id(), 
				request.source(), 
				request.address(), 
				request.city(), 
				request.state(), 
				request.zip(),
				request.price(), 
				request.bedrooms(), 
				request.bathrooms(), 
				request.sqft(), 
				request.latitude(),
				request.longitude(), 
				request.listedDate(), 
				request.status(), 
				request.description()
			);
	}
}