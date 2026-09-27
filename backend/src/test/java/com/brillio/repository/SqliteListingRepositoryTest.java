package com.brillio.repository;

import com.brillio.config.ListingSearchProperties;
import com.brillio.dto.ListingSearchCriteria;
import com.brillio.dto.ListingFilterOptions;
import com.brillio.dto.ListingSortField;
import com.brillio.dto.SortDirection;
import com.brillio.entity.Listing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
		ListingSearchProperties searchProperties = new ListingSearchProperties(100, 0.65, 0.35, 30);
		Clock clock = Clock.fixed(Instant.parse("2026-09-25T00:00:00Z"), ZoneOffset.UTC);
		repository = new SqliteListingRepository(jdbcTemplate, searchProperties, clock);
	}

	@Test
	void returnsDistinctFilterOptionsAndActualPriceBounds() {
		ListingFilterOptions options = repository.findFilterOptions();

		assertEquals(List.of("Fairfax", "Vienna"), options.cities());
		assertEquals(List.of(2, 3, 4), options.bedrooms());
		assertEquals(new BigDecimal("480000"), options.minPrice());
		assertEquals(new BigDecimal("510000"), options.maxPrice());
	}

	@Test
	void appliesComposedNumericCityAndCaseInsensitiveSubstringFilters() {
		ListingSearchCriteria criteria = new ListingSearchCriteria(
				new BigDecimal("490000"), new BigDecimal("505000"), 3,
				" vienna ", "FENCED", new BigDecimal("500000"), 1, 10,
				ListingSortField.RELEVANCE, SortDirection.DESC);

		List<Listing> listings = repository.findPage(criteria);

		assertEquals(List.of("A1"), listings.stream().map(listing -> listing.id()).toList());
		assertEquals("MLS_A", listings.getFirst().source());
	}

	@Test
	void supportsEveryOptionalFilterBeingOmittedAndLiteralLikeCharacters() {
		ListingSearchCriteria noFilters = new ListingSearchCriteria(
				null, null, null, null, null, new BigDecimal("500000"), 1, 10,
				ListingSortField.RELEVANCE, SortDirection.DESC);
		assertEquals(3, repository.findPage(noFilters).size());
		assertEquals(3, repository.countCandidates(noFilters));
		ListingSearchCriteria blankTextFilters = new ListingSearchCriteria(
				null, null, null, "  ", "  ", new BigDecimal("500000"), 1, 10,
				ListingSortField.RELEVANCE, SortDirection.DESC);
		assertEquals(3, repository.findPage(blankTextFilters).size());

		insert(listing("PERCENT", "MLS_A", "Vienna", 510000, 2, "100% fenced"));
		ListingSearchCriteria literalPercent = new ListingSearchCriteria(
				null, null, null, null, "100%", new BigDecimal("500000"), 1, 10,
				ListingSortField.RELEVANCE, SortDirection.DESC);

		assertEquals(List.of("PERCENT"), repository.findPage(literalPercent)
				.stream().map(listing -> listing.id()).toList());
	}

	@Test
	void mapsNullableColumnsBackToNull() {
		Listing sparseListing = new Listing("SPARSE", "MLS_A", null, null, null, null,
				null, null, null, null, null, null, null, null, null);
		insert(sparseListing);
		ListingSearchCriteria criteria = new ListingSearchCriteria(
				null, null, null, null, null, new BigDecimal("500000"), 1, 10,
				ListingSortField.RELEVANCE, SortDirection.DESC);

		Listing result = repository.findPage(criteria).stream()
				.filter(listing -> listing.id().equals("SPARSE"))
				.findFirst().orElseThrow();

		assertEquals(null, result.address());
		assertEquals(null, result.price());
		assertEquals(null, result.bedrooms());
		assertEquals(null, result.bathrooms());
		assertEquals(null, result.listedDate());
	}

	@Test
	void sortsByPriceAcrossPagesAndPlacesMissingPricesLast() {
		insert(new Listing("SPARSE", "MLS_C", null, null, null, null,
				null, null, null, null, null, null, null, null, null));
		ListingSearchCriteria firstPageCriteria = criteria(1, 2, ListingSortField.PRICE, SortDirection.DESC);
		ListingSearchCriteria secondPageCriteria = criteria(2, 2, ListingSortField.PRICE, SortDirection.DESC);

		assertEquals(List.of("MLS_A:A2", "MLS_A:A1"), repository.findPage(firstPageCriteria).stream()
				.map(listing -> listing.source() + ":" + listing.id()).toList());
		assertEquals(List.of("A1", "SPARSE"), repository.findPage(secondPageCriteria).stream()
				.map(listing -> listing.id()).toList());
		assertEquals(4, repository.countCandidates(firstPageCriteria));
	}

	@Test
	void sortsByTheSameRelevanceScoreUsedInSearch() {
		ListingSearchCriteria criteria = criteria(1, 10, ListingSortField.RELEVANCE, SortDirection.DESC);

		assertEquals(List.of("MLS_A:A1", "MLS_A:A2", "MLS_B:A1"), repository.findPage(criteria).stream()
				.map(listing -> listing.source() + ":" + listing.id()).toList());
	}

	@Test
	void supportsGlobalOrderingForEveryTableColumn() {
		jdbcTemplate.update("UPDATE listings SET bathrooms = 1.5, sqft = 900 WHERE source = 'MLS_A' AND id = 'A2'");
		jdbcTemplate.update("UPDATE listings SET bathrooms = 3.0, sqft = 1800 WHERE source = 'MLS_B' AND id = 'A1'");
		assertOrder(ListingSortField.IDS, SortDirection.ASC, List.of("MLS_A:A1", "MLS_A:A2", "MLS_B:A1"));
		assertOrder(ListingSortField.ADDRESS, SortDirection.ASC,
				List.of("MLS_A:A1", "MLS_B:A1", "MLS_A:A2"));
		assertOrder(ListingSortField.LOCATION, SortDirection.ASC,
				List.of("MLS_B:A1", "MLS_A:A1", "MLS_A:A2"));
		assertOrder(ListingSortField.BEDROOMS, SortDirection.DESC,
				List.of("MLS_B:A1", "MLS_A:A1", "MLS_A:A2"));
		assertOrder(ListingSortField.BATHROOMS, SortDirection.DESC,
				List.of("MLS_B:A1", "MLS_A:A1", "MLS_A:A2"));
		assertOrder(ListingSortField.SQFT, SortDirection.DESC,
				List.of("MLS_B:A1", "MLS_A:A1", "MLS_A:A2"));
		assertOrder(ListingSortField.DESCRIPTION, SortDirection.ASC,
				List.of("MLS_A:A2", "MLS_A:A1", "MLS_B:A1"));
		assertOrder(ListingSortField.STATUS, SortDirection.ASC,
				List.of("MLS_A:A1", "MLS_A:A2", "MLS_B:A1"));
		assertOrder(ListingSortField.RELEVANCE, SortDirection.ASC,
				List.of("MLS_B:A1", "MLS_A:A2", "MLS_A:A1"));
	}

	@Test
	void sortsListedDatesDescendingAcrossPagesAndPlacesMissingDatesLast() {
		jdbcTemplate.update("UPDATE listings SET listed_date = '2026-09-20' WHERE source = 'MLS_A' AND id = 'A2'");
		jdbcTemplate.update("UPDATE listings SET listed_date = '2026-09-10' WHERE source = 'MLS_B' AND id = 'A1'");
		insert(new Listing("NO_DATE", "MLS_C", null, null, null, null,
				null, null, null, null, null, null, null, null, null));

		assertOrder(ListingSortField.LISTED_DATE, SortDirection.DESC,
				List.of("MLS_A:A1", "MLS_A:A2", "MLS_B:A1", "MLS_C:NO_DATE"));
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

	@Test
	void insertsListingWithoutListedDate() {
		Listing listing = new Listing("NO_DATE", "MLS_C", "1 Main St", "Vienna", "VA", "22180",
				BigDecimal.valueOf(500000), 3, 2.0, 1200, 38.9, -77.2,
				null, "active", "Fenced yard");

		repository.insert(listing);

		assertEquals(Optional.of(listing), repository.findBySourceAndId("MLS_C", "NO_DATE"));
	}

	@Test
	void returnsZeroWhenCountQueryHasNoResult() {
		JdbcTemplate noResultJdbcTemplate = mock(JdbcTemplate.class);
		ListingSearchProperties searchProperties = new ListingSearchProperties(100, 0.65, 0.35, 30);
		Clock clock = Clock.fixed(Instant.parse("2026-09-25T00:00:00Z"), ZoneOffset.UTC);
		SqliteListingRepository noResultRepository = new SqliteListingRepository(
				noResultJdbcTemplate, searchProperties, clock);
		when(noResultJdbcTemplate.queryForObject(anyString(), eq(Long.class), any(Object[].class)))
				.thenReturn(null);

		assertEquals(0, noResultRepository.countCandidates(
				criteria(1, 10, ListingSortField.RELEVANCE, SortDirection.DESC)));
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

	private ListingSearchCriteria criteria(int page, int pageSize, ListingSortField sortBy, SortDirection direction) {
		return new ListingSearchCriteria(null, null, null, null, null,
				new BigDecimal("500000"), page, pageSize, sortBy, direction);
	}

	private void assertOrder(ListingSortField sortBy, SortDirection direction, List<String> expected) {
		ListingSearchCriteria criteria = criteria(1, 10, sortBy, direction);
		assertEquals(expected, repository.findPage(criteria).stream()
				.map(listing -> listing.source() + ":" + listing.id()).toList());
	}

	private Listing listing(String id, String source, String city, long price, int bedrooms, String description) {
		return new Listing(id, source, id + " Main St", city, "VA", "22180", BigDecimal.valueOf(price), bedrooms,
				2.0, 1200, 38.9, -77.2, LocalDate.parse("2026-09-25"), "active", description);
	}
}
