package com.brillio.repository;

import com.brillio.dto.ListingSearchCriteria;
import com.brillio.entity.Listing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SqliteListingRepositoryTest {
	@TempDir
	Path temporaryDirectory;
	private JdbcTemplate jdbcTemplate;
	private SqliteListingRepository repository;

	@BeforeEach
	void setUp() {
		DriverManagerDataSource dataSource = new DriverManagerDataSource(
				"jdbc:sqlite:" + temporaryDirectory.resolve("listings.db"));
		jdbcTemplate = new JdbcTemplate(dataSource);
		SqliteListingInitializer.createSchema(jdbcTemplate);
		insert(listing("A1", "MLS_A", "Vienna", 500000, 3, "Fenced yard and patio"));
		insert(listing("A2", "MLS_A", "Vienna", 510000, 2, "Fenced yard"));
		insert(listing("A1", "MLS_B", "Fairfax", 480000, 4, "Garden and deck"));
		repository = new SqliteListingRepository(jdbcTemplate);
	}

	@Test
	void appliesComposedNumericCityAndCaseInsensitiveSubstringFilters() {
		ListingSearchCriteria criteria = new ListingSearchCriteria(
				new BigDecimal("490000"), new BigDecimal("505000"), 3,
				" vienna ", "FENCED", new BigDecimal("500000"), 1, 10);

		List<Listing> listings = repository.findCandidates(criteria);

		assertEquals(List.of("A1"), listings.stream().map(listing -> listing.id()).toList());
		assertEquals("MLS_A", listings.getFirst().source());
	}

	@Test
	void supportsEveryOptionalFilterBeingOmittedAndLiteralLikeCharacters() {
		ListingSearchCriteria noFilters = new ListingSearchCriteria(
				null, null, null, null, null, new BigDecimal("500000"), 1, 10);
		assertEquals(3, repository.findCandidates(noFilters).size());
		ListingSearchCriteria blankTextFilters = new ListingSearchCriteria(
				null, null, null, "  ", "  ", new BigDecimal("500000"), 1, 10);
		assertEquals(3, repository.findCandidates(blankTextFilters).size());

		insert(listing("PERCENT", "MLS_A", "Vienna", 510000, 2, "100% fenced"));
		ListingSearchCriteria literalPercent = new ListingSearchCriteria(
				null, null, null, null, "100%", new BigDecimal("500000"), 1, 10);

		assertEquals(List.of("PERCENT"), repository.findCandidates(literalPercent)
				.stream().map(listing -> listing.id()).toList());
	}

	@Test
	void mapsNullableColumnsBackToNull() {
		Listing sparseListing = new Listing("SPARSE", "MLS_A", null, null, null, null,
				null, null, null, null, null, null, null, null, null);
		insert(sparseListing);
		ListingSearchCriteria criteria = new ListingSearchCriteria(
				null, null, null, null, null, new BigDecimal("500000"), 1, 10);

		Listing result = repository.findCandidates(criteria).stream()
				.filter(listing -> listing.id().equals("SPARSE"))
				.findFirst().orElseThrow();

		assertEquals(null, result.address());
		assertEquals(null, result.price());
		assertEquals(null, result.bedrooms());
		assertEquals(null, result.bathrooms());
		assertEquals(null, result.listedDate());
	}

	@Test
	void findsByCompositeSourceAndId() {
		Optional<Listing> result = repository.findBySourceAndId("MLS_B", "A1");

		assertEquals("A1", result.orElseThrow().id());
		assertEquals("MLS_B", result.orElseThrow().source());
		assertEquals(Optional.empty(), repository.findBySourceAndId("MLS_A", "MISSING"));
	}

	@Test
	void insertsAndReadsListingByCompositeSourceAndId() {
		Listing listing = listing("NEW", "MLS_C", "Fairfax", 620000, 4, "Large garden");

		repository.insert(listing);

		assertEquals(Optional.of(listing), repository.findBySourceAndId("MLS_C", "NEW"));
	}

	private void insert(Listing listing) {
		jdbcTemplate.update("""
				INSERT INTO listings (source, id, address, city, state, zip, price, bedrooms, bathrooms,
					sqft, latitude, longitude, listed_date, status, description)
				VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
				""", listing.source(), listing.id(), listing.address(), listing.city(), listing.state(), listing.zip(),
				listing.price(), listing.bedrooms(), listing.bathrooms(), listing.sqft(), listing.latitude(),
				listing.longitude(), listing.listedDate() == null ? null : listing.listedDate().toString(),
				listing.status(), listing.description());
	}

	private Listing listing(String id, String source, String city, long price, int bedrooms, String description) {
		return new Listing(id, source, id + " Main St", city, "VA", "22180", BigDecimal.valueOf(price), bedrooms,
				2.0, 1200, 38.9, -77.2, LocalDate.parse("2026-09-25"), "active", description);
	}
}
