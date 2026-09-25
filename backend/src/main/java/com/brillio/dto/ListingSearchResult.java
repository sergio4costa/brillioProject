package com.brillio.dto;

import com.brillio.entity.Listing;

public record ListingSearchResult(Listing listing, double relevanceScore) {
}