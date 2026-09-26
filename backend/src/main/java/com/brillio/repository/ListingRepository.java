package com.brillio.repository;

import com.brillio.dto.ListingSearchCriteria;
import com.brillio.entity.Listing;

import java.util.List;
import java.util.Optional;

public interface ListingRepository {
	List<Listing> findCandidates(ListingSearchCriteria criteria);

	Optional<Listing> findBySourceAndId(String source, String id);

	void insert(Listing listing);
}
