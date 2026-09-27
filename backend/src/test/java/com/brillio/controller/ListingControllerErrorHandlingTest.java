package com.brillio.controller;

import com.brillio.exception.InvalidListingSearchException;
import com.brillio.exception.InvalidListingException;
import com.brillio.exception.ListingAlreadyExistsException;
import com.brillio.exception.ListingNotFoundException;
import com.brillio.dto.ListingCreateRequest;
import com.brillio.dto.ListingResponse;
import com.brillio.service.ListingSearchService;
import com.brillio.service.ListingService;
import com.brillio.dto.ListingSearchCriteria;
import com.brillio.dto.ListingSearchPage;
import com.brillio.dto.ListingSearchResult;
import com.brillio.dto.ListingSortField;
import com.brillio.dto.SortDirection;
import com.brillio.entity.Listing;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:sqlite::memory:",
		"spring.datasource.hikari.maximum-pool-size=1"})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ListingControllerErrorHandlingTest {
	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ListingSearchService listingSearchService;

	@MockitoBean
	private ListingService listingService;

	@Test
	void bindsQueryParametersAndReturnsPagedResults() throws Exception {
		Listing listing = new Listing("A1", "MLS_A", "1 Main St", "Austin", "TX", "78701",
				new BigDecimal("450000"), 3, 2.0, 1200, 30.0, -97.0,
				LocalDate.parse("2026-09-01"), "active", "Fenced yard");
		ListingSearchPage page = new ListingSearchPage(
				List.of(new ListingSearchResult(ListingResponse.from(listing), 87.5)), 2, 5, 6, 2);
		when(listingSearchService.search(any())).thenReturn(page);

		mockMvc.perform(get("/api/listings")
				.param("minPrice", "400000")
				.param("maxPrice", "600000")
				.param("minBedrooms", "3")
				.param("city", "Austin")
				.param("keyword", "yard")
				.param("targetBudget", "500000")
				.param("page", "2")
				.param("pageSize", "5"))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(content().string(containsString("\"totalResults\":6")))
			.andExpect(content().string(containsString("\"relevanceScore\":87.5")));

		verify(listingSearchService).search(eq(new ListingSearchCriteria(
				new BigDecimal("400000"), new BigDecimal("600000"), 3, "Austin", "yard",
				new BigDecimal("500000"), 2, 5, ListingSortField.RELEVANCE, SortDirection.DESC)));
	}

	@Test
	void returnsBadRequestForInvalidSearchInput() throws Exception {
		when(listingSearchService.search(any()))
				.thenThrow(new InvalidListingSearchException("pageSize must be positive."));

		mockMvc.perform(get("/api/listings")
				.param("targetBudget", "500000")
				.param("page", "1")
				.param("pageSize", "10"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	void hidesInternalExceptionDetailsAndReturnsServerError() throws Exception {
		when(listingSearchService.search(any()))
				.thenThrow(new IllegalArgumentException("Unexpected repository failure."));

		mockMvc.perform(get("/api/listings")
				.param("targetBudget", "500000")
				.param("page", "1")
				.param("pageSize", "10"))
			.andExpect(status().isInternalServerError())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(content().string(not(containsString("Unexpected repository failure."))))
			.andExpect(content().string(containsString("An unexpected error occurred")));
	}

	@Test
	void returnsBadRequestWhenRequiredPaginationParameterIsMissing() throws Exception {
		mockMvc.perform(get("/api/listings")
				.param("targetBudget", "500000")
				.param("page", "1"))
			.andExpect(status().isBadRequest());
	}

	@Test
	void returnsBadRequestWhenNumericParameterHasInvalidFormat() throws Exception {
		mockMvc.perform(get("/api/listings")
				.param("targetBudget", "five hundred thousand")
				.param("page", "1")
				.param("pageSize", "10"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	void returnsPagedSearchResultForValidParameters() throws Exception {
		Listing listing = new Listing("A1", "MLS_A", "1 Main St", "Austin", "TX", "78701",
				new java.math.BigDecimal("450000"), 3, 2.0, 1200, 30.0, -97.0,
				java.time.LocalDate.parse("2026-09-01"), "active", "Fenced yard");
		when(listingSearchService.search(any())).thenReturn(new ListingSearchPage(
				List.of(new ListingSearchResult(ListingResponse.from(listing), 87.5)), 1, 5, 1, 1));

		mockMvc.perform(get("/api/listings")
				.param("targetBudget", "500000")
				.param("page", "1")
				.param("pageSize", "5"))
			.andExpect(status().isOk())
			.andExpect(MockMvcResultMatchers.jsonPath("$.results[0].listing.id").value("A1"))
			.andExpect(MockMvcResultMatchers.jsonPath("$.results[0].relevanceScore").value(87.5))
			.andExpect(MockMvcResultMatchers.jsonPath("$.totalPages").value(1));
	}

	@Test
	void returnsListingForCompositeSourceAndId() throws Exception {
		Listing listing = listing("A1", "MLS_A");
		when(listingService.findBySourceAndId("MLS_A", "A1")).thenReturn(ListingResponse.from(listing));

		mockMvc.perform(get("/api/listings/MLS_A/A1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value("A1"))
			.andExpect(jsonPath("$.source").value("MLS_A"));

		verify(listingService).findBySourceAndId("MLS_A", "A1");
	}

	@Test
	void returnsCreatedListingAfterPost() throws Exception {
		Listing listing = listing("A1", "MLS_A");
		ListingCreateRequest request = request("A1", "MLS_A");
		when(listingService.create(request)).thenReturn(ListingResponse.from(listing));

		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content(listingJson()))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value("A1"))
			.andExpect(jsonPath("$.source").value("MLS_A"));

		verify(listingService).create(eq(request));
	}

	@Test
	void returnsNotFoundForMissingCompositeKey() throws Exception {
		when(listingService.findBySourceAndId("MLS_A", "MISSING"))
				.thenThrow(new ListingNotFoundException("Listing not found."));

		mockMvc.perform(get("/api/listings/MLS_A/MISSING"))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	void returnsBadRequestForInvalidListing() throws Exception {
		when(listingService.create(any()))
				.thenThrow(new InvalidListingException("id must not be blank."));

		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content(listingJson()))
			.andExpect(status().isBadRequest());
	}

	@Test
	void returnsConflictForDuplicateListing() throws Exception {
		when(listingService.create(any()))
				.thenThrow(new ListingAlreadyExistsException("A listing already exists.", new RuntimeException()));

		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content(listingJson()))
			.andExpect(status().isConflict());
	}

	@Test
	void returnsBadRequestForMalformedListingJson() throws Exception {
		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{invalid-json"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	private Listing listing(String id, String source) {
		return new Listing(id, source, "1 Main St", "Austin", "TX", "78701",
				new BigDecimal("450000"), 3, 2.0, 1200, 30.0, -97.0,
				LocalDate.parse("2026-09-01"), "active", "Fenced yard");
	}

	private ListingCreateRequest request(String id, String source) {
		return new ListingCreateRequest(id, source, "1 Main St", "Austin", "TX", "78701",
				new BigDecimal("450000"), 3, 2.0, 1200, 30.0, -97.0,
				LocalDate.parse("2026-09-01"), "active", "Fenced yard");
	}

	private String listingJson() {
		return """
				{"id":"A1","source":"MLS_A","address":"1 Main St","city":"Austin",
				"state":"TX","zip":"78701","price":450000,"bedrooms":3,"bathrooms":2.0,
				"sqft":1200,"latitude":30.0,"longitude":-97.0,"listedDate":"2026-09-01",
				"status":"active","description":"Fenced yard"}
				""";
	}
}
