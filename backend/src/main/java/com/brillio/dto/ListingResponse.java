package com.brillio.dto;

import com.brillio.entity.Listing;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ListingResponse(
		String id,
		String source,
		String address,
		String city,
		String state,
		String zip,
		BigDecimal price,
		Integer bedrooms,
		Double bathrooms,
		Integer sqft,
		Double latitude,
		Double longitude,
		LocalDate listedDate,
		String status,
		String description
) {
	public static ListingResponse from(Listing listing) {
		return new ListingResponse(
				listing.id(), 
				listing.source(), 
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
				listing.listedDate(),
				listing.status(), 
				listing.description()
			);
	}
}
