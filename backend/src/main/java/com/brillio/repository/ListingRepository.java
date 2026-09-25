package com.brillio.repository;

import com.brillio.dto.ListingSearchCriteria;
import com.brillio.entity.Listing;

import java.util.List;

public interface ListingRepository {
	List<Listing> findCandidates(ListingSearchCriteria criteria);
}
