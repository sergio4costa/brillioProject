package com.brillio.repository;

import com.brillio.dto.ListingSearchCriteria;
import com.brillio.entity.Listing;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class SqliteListingRepository implements ListingRepository {
	private static final String SELECT_COLUMNS = "SELECT id, source, address, city, state, zip, price, "
			+ "bedrooms, bathrooms, sqft, latitude, longitude, listed_date, status, description FROM listings";

	private final JdbcTemplate jdbcTemplate;

	public SqliteListingRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public List<Listing> findCandidates(ListingSearchCriteria criteria) {
		StringBuilder sql = new StringBuilder(SELECT_COLUMNS).append(" WHERE 1 = 1");
		List<Object> parameters = new ArrayList<>();
		if (criteria.minPrice() != null) {
			sql.append(" AND price >= ?");
			parameters.add(criteria.minPrice());
		}
		if (criteria.maxPrice() != null) {
			sql.append(" AND price <= ?");
			parameters.add(criteria.maxPrice());
		}
		if (criteria.minBedrooms() != null) {
			sql.append(" AND bedrooms >= ?");
			parameters.add(criteria.minBedrooms());
		}
		if (criteria.city() != null && !criteria.city().isBlank()) {
			sql.append(" AND city = ? COLLATE NOCASE");
			parameters.add(criteria.city().trim());
		}
		if (criteria.keyword() != null && !criteria.keyword().isBlank()) {
			sql.append(" AND instr(lower(COALESCE(description, '')), lower(?)) > 0");
			parameters.add(criteria.keyword().trim());
		}
		return jdbcTemplate.query(sql.toString(), this::mapListing, parameters.toArray());
	}

	private Listing mapListing(ResultSet resultSet, int rowNumber) throws SQLException {
		return new Listing(
				resultSet.getString("id"),
				resultSet.getString("source"),
				resultSet.getString("address"),
				resultSet.getString("city"),
				resultSet.getString("state"),
				resultSet.getString("zip"),
				decimalValue(resultSet, "price"),
				integerValue(resultSet, "bedrooms"),
				doubleValue(resultSet, "bathrooms"),
				integerValue(resultSet, "sqft"),
				doubleValue(resultSet, "latitude"),
				doubleValue(resultSet, "longitude"),
				dateValue(resultSet, "listed_date"),
				resultSet.getString("status"),
				resultSet.getString("description"));
	}

	private BigDecimal decimalValue(ResultSet resultSet, String column) throws SQLException {
		String value = resultSet.getString(column);
		return value == null ? null : new BigDecimal(value);
	}

	private Integer integerValue(ResultSet resultSet, String column) throws SQLException {
		Number value = (Number) resultSet.getObject(column);
		return value == null ? null : value.intValue();
	}

	private Double doubleValue(ResultSet resultSet, String column) throws SQLException {
		Number value = (Number) resultSet.getObject(column);
		return value == null ? null : value.doubleValue();
	}

	private LocalDate dateValue(ResultSet resultSet, String column) throws SQLException {
		String value = resultSet.getString(column);
		return value == null ? null : LocalDate.parse(value);
	}
}
