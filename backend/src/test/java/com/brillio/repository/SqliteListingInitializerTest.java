package com.brillio.repository;

import com.brillio.config.ListingSearchProperties;
import com.brillio.entity.Listing;
import com.brillio.service.ListingValidationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SqliteListingInitializerTest {
	@TempDir
	Path temporaryDirectory;

	@Test
	void createsSchemaAndSeedsListingsFromJsonIntoAnEmptyDatabase() throws Exception {
		JdbcTemplate jdbcTemplate = jdbcTemplate();
		ResourceLoader resourceLoader = mock(ResourceLoader.class);
		Resource resource = mock(Resource.class);
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		Listing listing = listing("A1", "MLS_A");
		when(resourceLoader.getResource("classpath:listings.json")).thenReturn(resource);
		when(resource.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
		when(objectMapper.readValue(any(InputStream.class), eq(Listing[].class)))
				.thenReturn(new Listing[]{listing, listingWithoutDate()});
		SqliteListingInitializer initializer = new SqliteListingInitializer(
				jdbcTemplate, resourceLoader, objectMapper, validationService(), "classpath:listings.json");

		initializer.run(null);

		assertEquals(2, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM listings", Integer.class));
		assertEquals("A1", jdbcTemplate.queryForObject(
				"SELECT id FROM listings WHERE id = ?", String.class, "A1"));
		assertEquals("MLS_A", jdbcTemplate.queryForObject(
				"SELECT source FROM listings WHERE id = ?", String.class, "A1"));
		assertEquals(null, jdbcTemplate.queryForObject(
				"SELECT listed_date FROM listings WHERE id = ?", String.class, "NO_DATE"));
	}

	@Test
	void doesNotReloadSeedWhenDatabaseAlreadyContainsListings() {
		JdbcTemplate jdbcTemplate = jdbcTemplate();
		SqliteListingInitializer.createSchema(jdbcTemplate);
		jdbcTemplate.update("INSERT INTO listings(source, id) VALUES (?, ?)", "MLS_A", "EXISTING");
		ResourceLoader resourceLoader = mock(ResourceLoader.class);
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		SqliteListingInitializer initializer = new SqliteListingInitializer(
				jdbcTemplate, resourceLoader, objectMapper, validationService(), "classpath:listings.json");

		initializer.run(null);

		verify(resourceLoader, never()).getResource(any(String.class));
		verify(objectMapper, never()).readValue(any(InputStream.class), eq(Listing[].class));
		assertEquals(1, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM listings", Integer.class));
	}

	@Test
	void rejectsSeedListingsWithoutStableSourceIdentity() throws Exception {
		JdbcTemplate jdbcTemplate = jdbcTemplate();
		ResourceLoader resourceLoader = mock(ResourceLoader.class);
		Resource resource = mock(Resource.class);
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		when(resourceLoader.getResource("classpath:listings.json")).thenReturn(resource);
		when(resource.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
		when(objectMapper.readValue(any(InputStream.class), eq(Listing[].class)))
				.thenReturn(new Listing[]{listing("A1", " ")},
						new Listing[]{listing(" ", "MLS_A")},
						new Listing[]{listing("A1", null)},
						new Listing[]{listing(null, "MLS_A")});
		SqliteListingInitializer initializer = new SqliteListingInitializer(
				jdbcTemplate, resourceLoader, objectMapper, validationService(), "classpath:listings.json");

		assertThrows(IllegalStateException.class, () -> initializer.run(null));
		assertThrows(IllegalStateException.class, () -> initializer.run(null));
		assertThrows(IllegalStateException.class, () -> initializer.run(null));
		assertThrows(IllegalStateException.class, () -> initializer.run(null));
		assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM listings", Integer.class));
	}

	@Test
	void rejectsJsonNullInsteadOfAListingArray() throws Exception {
		JdbcTemplate jdbcTemplate = jdbcTemplate();
		ResourceLoader resourceLoader = mock(ResourceLoader.class);
		Resource resource = mock(Resource.class);
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		when(resourceLoader.getResource("classpath:listings.json")).thenReturn(resource);
		when(resource.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
		when(objectMapper.readValue(any(InputStream.class), eq(Listing[].class))).thenReturn(null);
		SqliteListingInitializer initializer = new SqliteListingInitializer(
				jdbcTemplate, resourceLoader, objectMapper, validationService(), "classpath:listings.json");

		assertThrows(IllegalStateException.class, () -> initializer.run(null));
	}

	@Test
	void acceptsEmptySeedArray() throws Exception {
		JdbcTemplate jdbcTemplate = jdbcTemplate();
		ResourceLoader resourceLoader = mock(ResourceLoader.class);
		Resource resource = mock(Resource.class);
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		when(resourceLoader.getResource("classpath:listings.json")).thenReturn(resource);
		when(resource.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
		when(objectMapper.readValue(any(InputStream.class), eq(Listing[].class))).thenReturn(new Listing[0]);
		SqliteListingInitializer initializer = new SqliteListingInitializer(
				jdbcTemplate, resourceLoader, objectMapper, validationService(), "classpath:listings.json");

		initializer.run(null);

		assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM listings", Integer.class));
	}

	@Test
	void wrapsFailureWhenReadingSeedResource() throws Exception {
		JdbcTemplate jdbcTemplate = jdbcTemplate();
		ResourceLoader resourceLoader = mock(ResourceLoader.class);
		Resource resource = mock(Resource.class);
		when(resourceLoader.getResource("classpath:listings.json")).thenReturn(resource);
		when(resource.getInputStream()).thenThrow(new java.io.IOException("unavailable"));
		SqliteListingInitializer initializer = new SqliteListingInitializer(
				jdbcTemplate, resourceLoader, mock(ObjectMapper.class), validationService(), "classpath:listings.json");

		assertThrows(IllegalStateException.class, () -> initializer.run(null));
	}

	private JdbcTemplate jdbcTemplate() {
		DriverManagerDataSource dataSource = new DriverManagerDataSource(
				"jdbc:sqlite:" + temporaryDirectory.resolve("listings.db"));
		return new JdbcTemplate(dataSource);
	}

	private ListingValidationService validationService() {
		return new ListingValidationService(new ListingSearchProperties(100, 0.65, 0.35, 30));
	}

	private Listing listing(String id, String source) {
		return new Listing(id, source, "123 Main St", "Vienna", "VA", "22180",
				new BigDecimal("500000"), 3, 2.0, 1200, 38.9, -77.2,
				LocalDate.parse("2026-09-25"), "active", "Fenced yard");
	}

	private Listing listingWithoutDate() {
		return new Listing("NO_DATE", "MLS_A", "456 Oak St", "Vienna", "VA", "22180",
				new BigDecimal("520000"), 3, 2.0, 1200, 38.9, -77.2, null, "active", "Garden");
	}
}
