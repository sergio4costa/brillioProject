package com.brillio.repository;

import com.brillio.dto.ListingSearchCriteria;
import com.brillio.dto.ListingFilterOptions;
import com.brillio.entity.Listing;

import java.util.List;
import java.util.Optional;

public interface ListingRepository {
	ListingFilterOptions findFilterOptions();

	List<Listing> findPage(ListingSearchCriteria criteria);

	long countCandidates(ListingSearchCriteria criteria);

	Optional<Listing> findBySourceAndId(String source, String id);

	void insert(Listing listing);
}
