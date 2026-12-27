package com.brillio.repository;

import java.util.Collections;
import java.util.List;

final class SqliteListingSchema {

	static final String SELECT_COLUMN_LIST = String.join(", ",
			SqliteListingNames.ID, SqliteListingNames.SOURCE, SqliteListingNames.ADDRESS,
			SqliteListingNames.CITY, SqliteListingNames.STATE, SqliteListingNames.ZIP, SqliteListingNames.PRICE,
			SqliteListingNames.BEDROOMS, SqliteListingNames.BATHROOMS, SqliteListingNames.SQFT,
			SqliteListingNames.LATITUDE, SqliteListingNames.LONGITUDE, SqliteListingNames.LISTED_DATE,
			SqliteListingNames.STATUS, SqliteListingNames.DESCRIPTION);

	private static final List<String> INSERT_COLUMNS = List.of(
			SqliteListingNames.SOURCE, SqliteListingNames.ID, SqliteListingNames.ADDRESS,
			SqliteListingNames.CITY, SqliteListingNames.STATE, SqliteListingNames.ZIP, SqliteListingNames.PRICE,
			SqliteListingNames.BEDROOMS, SqliteListingNames.BATHROOMS, SqliteListingNames.SQFT,
			SqliteListingNames.LATITUDE, SqliteListingNames.LONGITUDE, SqliteListingNames.LISTED_DATE,
			SqliteListingNames.STATUS, SqliteListingNames.DESCRIPTION);

	private static final String INSERT_COLUMN_LIST = String.join(", ", INSERT_COLUMNS);

	private static final String INSERT_VALUES = String.join(", ", Collections.nCopies(INSERT_COLUMNS.size(), "?"));
	
	static final String INSERT_LISTING = "INSERT INTO " + SqliteListingNames.TABLE + " (" + INSERT_COLUMN_LIST
			+ ") VALUES (" + INSERT_VALUES + ")";

	static final String INSERT_SEED_LISTING = INSERT_LISTING + " ON CONFLICT(" + SqliteListingNames.SOURCE + ", "
			+ SqliteListingNames.ID + ") DO NOTHING";

	static final String COUNT_LISTINGS = "SELECT COUNT(*) FROM " + SqliteListingNames.TABLE;

	static final String SELECT_CITIES = "SELECT " + SqliteListingNames.CITY + " FROM "
			+ SqliteListingNames.TABLE + " WHERE " + SqliteListingNames.CITY + " IS NOT NULL AND TRIM("
			+ SqliteListingNames.CITY + ") <> '' GROUP BY " + SqliteListingNames.CITY + " COLLATE NOCASE ORDER BY "
			+ SqliteListingNames.CITY + " COLLATE NOCASE";
	
			static final String SELECT_BEDROOM_OPTIONS = "SELECT DISTINCT " + SqliteListingNames.BEDROOMS + " FROM "
			+ SqliteListingNames.TABLE + " WHERE " + SqliteListingNames.BEDROOMS + " IS NOT NULL ORDER BY "
			+ SqliteListingNames.BEDROOMS;
	
			static final String SELECT_PRICE_BOUNDS = "SELECT MIN(" + SqliteListingNames.PRICE + ") AS min_price, MAX("
			+ SqliteListingNames.PRICE + ") AS max_price FROM " + SqliteListingNames.TABLE;

	static final String CREATE_TABLE = """
			CREATE TABLE IF NOT EXISTS %s (
				%s TEXT NOT NULL,
				%s TEXT NOT NULL,
				%s TEXT,
				%s TEXT,
				%s TEXT,
				%s TEXT,
				%s NUMERIC,
				%s INTEGER,
				%s REAL,
				%s INTEGER,
				%s REAL,
				%s REAL,
				%s TEXT,
				%s TEXT,
				%s TEXT,
				PRIMARY KEY (%s, %s)
			)
			""".formatted(
				SqliteListingNames.TABLE, 
				SqliteListingNames.SOURCE, 
				SqliteListingNames.ID,
			SqliteListingNames.ADDRESS, 
			SqliteListingNames.CITY, 
			SqliteListingNames.STATE, 
			SqliteListingNames.ZIP,
			SqliteListingNames.PRICE, 
			SqliteListingNames.BEDROOMS, 
			SqliteListingNames.BATHROOMS,
			SqliteListingNames.SQFT, 
			SqliteListingNames.LATITUDE, 
			SqliteListingNames.LONGITUDE,
			SqliteListingNames.LISTED_DATE, 
			SqliteListingNames.STATUS, 
			SqliteListingNames.DESCRIPTION,
			SqliteListingNames.SOURCE, 
			SqliteListingNames.ID
		);
      
	static final String CREATE_CITY_PRICE_INDEX = "CREATE INDEX IF NOT EXISTS idx_listings_city_price ON "
			+ SqliteListingNames.TABLE + "(" + SqliteListingNames.CITY + " COLLATE NOCASE, "
			+ SqliteListingNames.PRICE + ")";
	
      static final String CREATE_PRICE_INDEX = "CREATE INDEX IF NOT EXISTS idx_listings_price ON "
			+ SqliteListingNames.TABLE + "(" + SqliteListingNames.PRICE + ")";
	
      static final String CREATE_BEDROOMS_INDEX = "CREATE INDEX IF NOT EXISTS idx_listings_bedrooms ON "
			+ SqliteListingNames.TABLE + "(" + SqliteListingNames.BEDROOMS + ")";

	private SqliteListingSchema() { }
}