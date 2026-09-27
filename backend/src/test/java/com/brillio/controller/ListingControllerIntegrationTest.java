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

	private String listingJson() {
		return """
				{"id":"INTEGRATION","source":"TEST","address":"1 Integration St","city":"Austin",
				"state":"TX","zip":"78701","price":450000,"bedrooms":3,"bathrooms":2.0,
				"sqft":1200,"latitude":30.0,"longitude":-97.0,"listedDate":"2026-09-01",
				"status":"active","description":"Integration test listing"}
				""";
	}
}
