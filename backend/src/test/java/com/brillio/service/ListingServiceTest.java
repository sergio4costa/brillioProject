package com.brillio.service;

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
		Listing listing = listing("A1", "MLS_A");

		assertEquals(listing, listingService.create(listing));
		verify(listingRepository).insert(listing);
	}

	@Test
	void rejectsMissingListingKeyBeforeInsert() {
		Listing missingSource = listing("A1", "");
		Listing missingId = listing("", "MLS_A");

		assertThrows(InvalidListingException.class, () -> listingService.create(missingSource));
		assertThrows(InvalidListingException.class, () -> listingService.create(missingId));
		assertThrows(InvalidListingException.class, () -> listingService.create(null));
		verify(listingRepository, never()).insert(null);
	}

	@Test
	void convertsDuplicateRepositoryErrorToConflictException() {
		Listing listing = listing("A1", "MLS_A");
		whenInsertThrowsDuplicate(listing);

		assertThrows(ListingAlreadyExistsException.class, () -> listingService.create(listing));
	}

	@Test
	void findsListingByCompositeKey() {
		Listing listing = listing("A1", "MLS_A");
		when(listingRepository.findBySourceAndId("MLS_A", "A1")).thenReturn(Optional.of(listing));

		assertEquals(listing, listingService.findBySourceAndId("MLS_A", "A1"));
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
		return new Listing(id, source, "1 Main St", "Vienna", "VA", "22180",
				new BigDecimal("500000"), 3, 2.0, 1200, 38.9, -77.2,
				LocalDate.parse("2026-09-25"), "active", "Fenced yard");
	}
}
