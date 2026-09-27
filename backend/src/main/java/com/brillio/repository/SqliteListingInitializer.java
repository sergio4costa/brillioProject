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
		long listingCount = jdbcTemplate.queryForObject(SqliteListingSchema.COUNT_LISTINGS, Long.class);
		if (listingCount > 0) {
			return;
		}
		seedListings();
	}

	static void createSchema(JdbcTemplate jdbcTemplate) {
		jdbcTemplate.execute(SqliteListingSchema.CREATE_TABLE);
		jdbcTemplate.execute(SqliteListingSchema.CREATE_CITY_PRICE_INDEX);
		jdbcTemplate.execute(SqliteListingSchema.CREATE_PRICE_INDEX);
		jdbcTemplate.execute(SqliteListingSchema.CREATE_BEDROOMS_INDEX);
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
				jdbcTemplate.update(SqliteListingSchema.INSERT_SEED_LISTING,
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
