package com.brillio.repository;

import com.brillio.dto.ListingSearchCriteria;
import com.brillio.dto.ListingFilterOptions;
import com.brillio.dto.ListingSortField;
import com.brillio.entity.Listing;
import com.brillio.config.ListingSearchProperties;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class SqliteListingRepository implements ListingRepository {

	private static final String SELECT_COLUMNS = "SELECT " + SqliteListingSchema.SELECT_COLUMN_LIST
			+ " FROM " + SqliteListingNames.TABLE;

	private static final String INSERT_LISTING = SqliteListingSchema.INSERT_LISTING;

	private final JdbcTemplate jdbcTemplate;
	private final ListingSearchProperties searchProperties;
	private final Clock clock;

	public SqliteListingRepository(
			JdbcTemplate jdbcTemplate,
			ListingSearchProperties searchProperties,
			Clock clock
		) {
		this.jdbcTemplate = jdbcTemplate;
		this.searchProperties = searchProperties;
		this.clock = clock;
	}

	@Override
	public ListingFilterOptions findFilterOptions() {
		List<String> cities = jdbcTemplate.queryForList(SqliteListingSchema.SELECT_CITIES, String.class);

		List<Integer> bedrooms = jdbcTemplate.query(SqliteListingSchema.SELECT_BEDROOM_OPTIONS,
				(resultSet, rowNumber) -> ((Number) resultSet.getObject(1)).intValue());

		List<PriceBounds> priceBounds = jdbcTemplate.query(SqliteListingSchema.SELECT_PRICE_BOUNDS,
				(resultSet, rowNumber) -> new PriceBounds(
						decimalValue(resultSet, "min_price"), decimalValue(resultSet, "max_price")));
		PriceBounds bounds = priceBounds.getFirst();

		return new ListingFilterOptions(cities, bedrooms, bounds.minPrice(), bounds.maxPrice());
	}

	@Override
	public List<Listing> findPage(ListingSearchCriteria criteria) {
		StringBuilder sql = new StringBuilder(SELECT_COLUMNS).append(" WHERE 1 = 1");
		List<Object> parameters = new ArrayList<>();

		appendFilters(sql, parameters, criteria);
		sql.append(" ORDER BY ").append(orderBy(criteria, parameters));
		sql.append(" LIMIT ? OFFSET ?");

		parameters.add(criteria.pageSize());
		parameters.add((long) (criteria.page() - 1) * criteria.pageSize());
		
		return jdbcTemplate.query(sql.toString(), this::mapListing, parameters.toArray());
	}

	@Override
	public long countCandidates(ListingSearchCriteria criteria) {
		StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM ")
				.append(SqliteListingNames.TABLE).append(" WHERE 1 = 1");

		List<Object> parameters = new ArrayList<>();
		appendFilters(sql, parameters, criteria);

		Long count = jdbcTemplate.queryForObject(sql.toString(), Long.class, parameters.toArray());
		return count == null ? 0 : count;
	}

	private void appendFilters(
			StringBuilder sql,
			List<Object> parameters,
			ListingSearchCriteria criteria
		) {
		if (criteria.minPrice() != null) {
			sql.append(" AND ").append(SqliteListingNames.PRICE).append(" >= ?");
			parameters.add(criteria.minPrice());
		}
		if (criteria.maxPrice() != null) {
			sql.append(" AND ").append(SqliteListingNames.PRICE).append(" <= ?");
			parameters.add(criteria.maxPrice());
		}
		if (criteria.minBedrooms() != null) {
			sql.append(" AND ").append(SqliteListingNames.BEDROOMS).append(" >= ?");
			parameters.add(criteria.minBedrooms());
		}
		if (criteria.city() != null && !criteria.city().isBlank()) {
			sql.append(" AND ").append(SqliteListingNames.CITY).append(" = ? COLLATE NOCASE");
			parameters.add(criteria.city().trim());
		}
		if (criteria.keyword() != null && !criteria.keyword().isBlank()) {
			sql.append(" AND instr(lower(COALESCE(").append(SqliteListingNames.DESCRIPTION)
					.append(", '')), lower(?)) > 0");
			parameters.add(criteria.keyword().trim());
		}
	}

	private String orderBy(ListingSearchCriteria criteria, List<Object> parameters) {
		String direction = criteria.sortDirection().name();

		String order = switch (criteria.sortBy()) {
			case IDS -> SqliteListingNames.SOURCE + " COLLATE NOCASE " + direction + ", "
					+ SqliteListingNames.ID + " COLLATE NOCASE " + direction;
			case ADDRESS -> nullableTextOrder(SqliteListingNames.ADDRESS, direction);
			case LOCATION -> nullableTextOrder(SqliteListingNames.CITY, direction) + ", "
					+ nullableTextOrder(SqliteListingNames.STATE, direction) + ", "
					+ nullableTextOrder(SqliteListingNames.ZIP, direction);
			case PRICE -> nullableValueOrder(SqliteListingNames.PRICE, direction);
			case LISTED_DATE -> nullableValueOrder(SqliteListingNames.LISTED_DATE, direction);
			case BEDROOMS -> nullableValueOrder(SqliteListingNames.BEDROOMS, direction);
			case BATHROOMS -> nullableValueOrder(SqliteListingNames.BATHROOMS, direction);
			case SQFT -> nullableValueOrder(SqliteListingNames.SQFT, direction);
			case DESCRIPTION -> nullableTextOrder(SqliteListingNames.DESCRIPTION, direction);
			case STATUS -> nullableTextOrder(SqliteListingNames.STATUS, direction);
			case RELEVANCE -> relevanceOrder(parameters, criteria);
		};
		if (criteria.sortBy() == ListingSortField.IDS) {
			return order;
		}
		return order + ", " + SqliteListingNames.SOURCE + " COLLATE NOCASE ASC, "
				+ SqliteListingNames.ID + " COLLATE NOCASE ASC";
	}

	private String relevanceOrder(List<Object> parameters, ListingSearchCriteria criteria) {
		parameters.add(searchProperties.budgetWeight());
		parameters.add(criteria.targetBudget());
		parameters.add(criteria.targetBudget().doubleValue());
		parameters.add(searchProperties.recencyWeight());
		parameters.add(LocalDate.now(clock).toString());
		parameters.add(searchProperties.recencyWindowDays());
		parameters.add(searchProperties.budgetWeight() + searchProperties.recencyWeight());

		return "ROUND(100 * ((? * CASE WHEN " + SqliteListingNames.PRICE + " IS NULL THEN 0.0 ELSE "
				+ "MAX(0.0, 1.0 - ABS(" + SqliteListingNames.PRICE + " - ?) / ?) END) + "
				+ "(? * CASE WHEN " + SqliteListingNames.LISTED_DATE + " IS NULL THEN 0.0 ELSE "
				+ "EXP(-MAX(0.0, JULIANDAY(?) - JULIANDAY(" + SqliteListingNames.LISTED_DATE
				+ ")) / ?) END)) / ?, 2) " + criteria.sortDirection().name() + ", "
				+ nullableValueOrder(SqliteListingNames.LISTED_DATE, "DESC");
	}

	private String nullableTextOrder(String column, String direction) {
		return "CASE WHEN " + column + " IS NULL THEN 1 ELSE 0 END ASC, "
				+ column + " COLLATE NOCASE " + direction;
	}

	private String nullableValueOrder(String column, String direction) {
		return "CASE WHEN " + column + " IS NULL THEN 1 ELSE 0 END ASC, "
				+ column + " " + direction;
	}

	@Override
	public Optional<Listing> findBySourceAndId(String source, String id) {
		String sql = SELECT_COLUMNS + " WHERE " + SqliteListingNames.SOURCE + " = ? AND "
				+ SqliteListingNames.ID + " = ?";
				
		List<Listing> listings = jdbcTemplate.query(sql, this::mapListing, source, id);
		return listings.stream().findFirst();
	}

	@Override
	public void insert(Listing listing) {
		jdbcTemplate.update(
			INSERT_LISTING,
			listing.source(), 
			listing.id(), 
			listing.address(), 
			listing.city(), 
			listing.state(), 
			listing.zip(),
			listing.price(), 
			listing.bedrooms(), 
			listing.bathrooms(), 
			listing.sqft(), 
			listing.latitude(),
			listing.longitude(), 
			listing.listedDate() == null ? null : listing.listedDate().toString(),
			listing.status(), 
			listing.description()
		);
	}

	private Listing mapListing(ResultSet resultSet, int rowNumber) throws SQLException {
		return new Listing(
				resultSet.getString(SqliteListingNames.ID),
				resultSet.getString(SqliteListingNames.SOURCE),
				resultSet.getString(SqliteListingNames.ADDRESS),
				resultSet.getString(SqliteListingNames.CITY),
				resultSet.getString(SqliteListingNames.STATE),
				resultSet.getString(SqliteListingNames.ZIP),
				decimalValue(resultSet, SqliteListingNames.PRICE),
				integerValue(resultSet, SqliteListingNames.BEDROOMS),
				doubleValue(resultSet, SqliteListingNames.BATHROOMS),
				integerValue(resultSet, SqliteListingNames.SQFT),
				doubleValue(resultSet, SqliteListingNames.LATITUDE),
				doubleValue(resultSet, SqliteListingNames.LONGITUDE),
				dateValue(resultSet, SqliteListingNames.LISTED_DATE),
				resultSet.getString(SqliteListingNames.STATUS),
				resultSet.getString(SqliteListingNames.DESCRIPTION));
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

	private record PriceBounds(BigDecimal minPrice, BigDecimal maxPrice) { }
}
