package com.brillio.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:sqlite::memory:",
		"spring.datasource.hikari.maximum-pool-size=1"})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ListingControllerIntegrationTest {
	@Autowired
	private MockMvc mockMvc;

	@Test
	void createsAndRetrievesListingThroughSQLite() throws Exception {
		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content(listingJson()))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value("INTEGRATION"))
			.andExpect(jsonPath("$.source").value("TEST"));

		mockMvc.perform(get("/api/listings/TEST/INTEGRATION"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.address").value("1 Integration St"))
			.andExpect(jsonPath("$.status").value("active"));
	}

	@Test
	void sortsGloballyByRequestedPriceBeforePaginating() throws Exception {
		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content(sortedListingJson("SORT_LOW", 400000)))
			.andExpect(status().isCreated());
		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content(sortedListingJson("SORT_HIGH", 700000)))
			.andExpect(status().isCreated());

		mockMvc.perform(get("/api/listings")
				.param("city", "SortCity")
				.param("targetBudget", "500000")
				.param("page", "1")
				.param("pageSize", "1")
				.param("sortBy", "PRICE")
				.param("sortDirection", "DESC"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.results[0].listing.id").value("SORT_HIGH"))
			.andExpect(jsonPath("$.totalResults").value(2))
			.andExpect(jsonPath("$.totalPages").value(2));

		mockMvc.perform(get("/api/listings")
				.param("city", "SortCity")
				.param("targetBudget", "500000")
				.param("page", "2")
				.param("pageSize", "1")
				.param("sortBy", "PRICE")
				.param("sortDirection", "DESC"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.results[0].listing.id").value("SORT_LOW"));
	}

	@Test
	void returnsFilterOptionsFromStoredListings() throws Exception {
		mockMvc.perform(get("/api/listings/filter-options"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.cities").isArray())
			.andExpect(jsonPath("$.cities").isNotEmpty())
			.andExpect(jsonPath("$.bedrooms").isArray())
			.andExpect(jsonPath("$.minPrice").isNumber())
			.andExpect(jsonPath("$.maxPrice").isNumber());
	}

	private String sortedListingJson(String id, int price) {
		return """
				{"id":"%s","source":"TEST","address":"1 Sort St","city":"SortCity",
				"state":"VA","zip":"22150","price":%d,"bedrooms":2,"bathrooms":1.0,
				"sqft":900,"listedDate":"2026-09-25","status":"active","description":"Sorted test"}
				""".formatted(id, price);
	}

	private String listingJson() {
		return """
				{"id":"INTEGRATION","source":"TEST","address":"1 Integration St","city":"Austin",
				"state":"TX","zip":"78701","price":450000,"bedrooms":3,"bathrooms":2.0,
				"sqft":1200,"latitude":30.0,"longitude":-97.0,"listedDate":"2026-09-01",
				"status":"active","description":"Integration test listing"}
				""";
	}
}
