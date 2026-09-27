package com.brillio.service;

import com.brillio.dto.ListingCreateRequest;
import com.brillio.dto.ListingResponse;
import com.brillio.entity.Listing;
import com.brillio.exception.InvalidListingException;
import com.brillio.exception.ListingAlreadyExistsException;
import com.brillio.exception.ListingNotFoundException;
import com.brillio.repository.ListingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

class ListingServiceTest {
	private ListingRepository listingRepository;
	private ListingService listingService;
	private ListingValidationService validationService;

	@BeforeEach
	void setUp() {
		listingRepository = mock(ListingRepository.class);
		validationService = mock(ListingValidationService.class);
		listingService = new ListingService(listingRepository, validationService);
	}

	@Test
	void createsListingWithValidCompositeKey() {
		ListingCreateRequest request = request("A1", "MLS_A");
		Listing listing = entity(request);

		assertEquals(ListingResponse.from(listing), listingService.create(request));
		verify(validationService).validateCreateRequest(request);
		verify(listingRepository).insert(listing);
	}

	@Test
	void doesNotPersistWhenCentralValidationRejectsRequest() {
		ListingCreateRequest request = request("A1", "MLS_A");
		doThrow(new InvalidListingException("Invalid listing."))
				.when(validationService).validateCreateRequest(request);

		assertThrows(InvalidListingException.class, () -> listingService.create(request));
		verify(listingRepository, never()).insert(entity(request));
	}

	@Test
	void convertsDuplicateRepositoryErrorToConflictException() {
		ListingCreateRequest request = request("A1", "MLS_A");
		whenInsertThrowsDuplicate(entity(request));

		assertThrows(ListingAlreadyExistsException.class, () -> listingService.create(request));
	}

	@Test
	void findsListingByCompositeKey() {
		Listing listing = listing("A1", "MLS_A");
		when(listingRepository.findBySourceAndId("MLS_A", "A1")).thenReturn(Optional.of(listing));

		assertEquals(ListingResponse.from(listing), listingService.findBySourceAndId("MLS_A", "A1"));
	}

	@Test
	void throwsNotFoundWhenCompositeKeyDoesNotExist() {
		when(listingRepository.findBySourceAndId("MLS_A", "A1")).thenReturn(Optional.empty());

		assertThrows(ListingNotFoundException.class,
				() -> listingService.findBySourceAndId("MLS_A", "A1"));
	}

	private void whenInsertThrowsDuplicate(Listing listing) {
		org.mockito.Mockito.doThrow(new DuplicateKeyException("duplicate"))
				.when(listingRepository).insert(listing);
	}

	private Listing listing(String id, String source) {
		return entity(request(id, source));
	}

	private ListingCreateRequest request(String id, String source) {
		return new ListingCreateRequest(id, source, "1 Main St", "Vienna", "VA", "22180",
				new BigDecimal("500000"), 3, 2.0, 1200, 38.9, -77.2,
				LocalDate.parse("2026-09-25"), "active", "Fenced yard");
	}

	private Listing entity(ListingCreateRequest request) {
		return new Listing(request.id(), request.source(), request.address(), request.city(), request.state(),
				request.zip(), request.price(), request.bedrooms(), request.bathrooms(), request.sqft(),
				request.latitude(), request.longitude(), request.listedDate(), request.status(), request.description());
	}
}
