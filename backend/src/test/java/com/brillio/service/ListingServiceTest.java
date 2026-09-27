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

class ListingServiceTest {
	private ListingRepository listingRepository;
	private ListingService listingService;

	@BeforeEach
	void setUp() {
		listingRepository = mock(ListingRepository.class);
		listingService = new ListingService(listingRepository);
	}

	@Test
	void createsListingWithValidCompositeKey() {
		ListingCreateRequest request = request("A1", "MLS_A");
		Listing listing = entity(request);

		assertEquals(ListingResponse.from(listing), listingService.create(request));
		verify(listingRepository).insert(listing);
	}

	@Test
	void rejectsMissingListingKeyBeforeInsert() {
		ListingCreateRequest missingSource = request("A1", "");
		ListingCreateRequest missingId = request("", "MLS_A");
		ListingCreateRequest nullSource = requestWithKey("A1", null, "active");
		ListingCreateRequest nullId = requestWithKey(null, "MLS_A", "active");

		assertThrows(InvalidListingException.class, () -> listingService.create(missingSource));
		assertThrows(InvalidListingException.class, () -> listingService.create(missingId));
		assertThrows(InvalidListingException.class, () -> listingService.create(nullSource));
		assertThrows(InvalidListingException.class, () -> listingService.create(nullId));
		assertThrows(InvalidListingException.class, () -> listingService.create(null));
		verify(listingRepository, never()).insert(null);
	}

	@Test
	void rejectsInvalidNumericValuesAndStatusBeforeInsert() {
		assertThrows(InvalidListingException.class,
				() -> listingService.create(requestWith(price(-1), null, null, null, "active")));
		assertThrows(InvalidListingException.class,
				() -> listingService.create(requestWith(null, -1, null, null, "active")));
		assertThrows(InvalidListingException.class,
				() -> listingService.create(requestWith(null, null, -1.0, null, "active")));
		assertThrows(InvalidListingException.class,
				() -> listingService.create(requestWith(null, null, null, -1, "active")));
		assertThrows(InvalidListingException.class,
				() -> listingService.create(requestWith(null, null, null, null, "unknown")));
		assertThrows(InvalidListingException.class,
				() -> listingService.create(requestWithKey("A1", "MLS_A", null)));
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
		return requestWithKey(id, source, "active");
	}

	private ListingCreateRequest requestWithKey(String id, String source, String status) {
		return new ListingCreateRequest(id, source, "1 Main St", "Vienna", "VA", "22180",
				new BigDecimal("500000"), 3, 2.0, 1200, 38.9, -77.2,
				LocalDate.parse("2026-09-25"), status, "Fenced yard");
	}

	private ListingCreateRequest requestWith(
			BigDecimal price, Integer bedrooms, Double bathrooms, Integer sqft, String status) {
		return new ListingCreateRequest("A1", "MLS_A", "1 Main St", "Vienna", "VA", "22180",
				price, bedrooms, bathrooms, sqft, 38.9, -77.2,
				LocalDate.parse("2026-09-25"), status, "Fenced yard");
	}

	private BigDecimal price(long value) {
		return BigDecimal.valueOf(value);
	}

	private Listing entity(ListingCreateRequest request) {
		return new Listing(request.id(), request.source(), request.address(), request.city(), request.state(),
				request.zip(), request.price(), request.bedrooms(), request.bathrooms(), request.sqft(),
				request.latitude(), request.longitude(), request.listedDate(), request.status(), request.description());
	}
}
