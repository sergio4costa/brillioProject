package com.brillio.repository;

import com.brillio.entity.Listing;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

@Component
public class SqliteListingInitializer implements ApplicationRunner {
	private static final String INSERT_LISTING = "INSERT INTO listings (source, id, address, city, state, zip, "
			+ "price, bedrooms, bathrooms, sqft, latitude, longitude, listed_date, status, description) "
			+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT(source, id) DO NOTHING";

	private final JdbcTemplate jdbcTemplate;
	private final ResourceLoader resourceLoader;
	private final ObjectMapper objectMapper;
	private final String seedResource;

	public SqliteListingInitializer(
			JdbcTemplate jdbcTemplate,
			ResourceLoader resourceLoader,
			ObjectMapper objectMapper,
			@Value("${app.listings.seed-json-resource}") String seedResource) {
		this.jdbcTemplate = jdbcTemplate;
		this.resourceLoader = resourceLoader;
		this.objectMapper = objectMapper;
		this.seedResource = seedResource;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments arguments) {
		createSchema(jdbcTemplate);
		long listingCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM listings", Long.class);
		if (listingCount > 0) {
			return;
		}
		seedListings();
	}

	static void createSchema(JdbcTemplate jdbcTemplate) {
		jdbcTemplate.execute("""
				CREATE TABLE IF NOT EXISTS listings (
					source TEXT NOT NULL,
					id TEXT NOT NULL,
					address TEXT,
					city TEXT,
					state TEXT,
					zip TEXT,
					price NUMERIC,
					bedrooms INTEGER,
					bathrooms REAL,
					sqft INTEGER,
					latitude REAL,
					longitude REAL,
					listed_date TEXT,
					status TEXT,
					description TEXT,
					PRIMARY KEY (source, id)
				)
				""");
		jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_listings_city_price "
				+ "ON listings(city COLLATE NOCASE, price)");
		jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_listings_price ON listings(price)");
		jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_listings_bedrooms ON listings(bedrooms)");
	}

	private void seedListings() {
		try (InputStream inputStream = resourceLoader.getResource(seedResource).getInputStream()) {
			Listing[] listings = objectMapper.readValue(inputStream, Listing[].class);
			if (listings == null) {
				throw new IllegalStateException("Listing seed data must be a JSON array.");
			}
			for (Listing listing : listings) {
				if (listing.source() == null || listing.source().isBlank()
						|| listing.id() == null || listing.id().isBlank()) {
					throw new IllegalStateException("Each listing seed must have a non-blank source and id.");
				}
				jdbcTemplate.update(INSERT_LISTING,
						listing.source(), listing.id(), listing.address(), listing.city(),
						listing.state(), listing.zip(),
						listing.price(), listing.bedrooms(), listing.bathrooms(), listing.sqft(), listing.latitude(),
						listing.longitude(), listing.listedDate() == null ? null : listing.listedDate().toString(),
						listing.status(), listing.description());
			}
		} catch (IOException exception) {
			throw new IllegalStateException("Unable to load listing seed data from " + seedResource, exception);
		}
	}
}
