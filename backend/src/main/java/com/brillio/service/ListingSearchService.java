package com.brillio.service;

import com.brillio.dto.ListingSearchCriteria;
import com.brillio.dto.ListingFilterOptions;
import com.brillio.dto.ListingSearchPage;
import com.brillio.dto.ListingSearchResult;
import com.brillio.dto.ListingResponse;
import com.brillio.repository.ListingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListingSearchService {
	private final ListingRepository listingRepository;
	private final ListingInputValidationService inputValidationService;
	private final ListingRelevanceScoringService scoringService;

	public ListingSearchService(
			ListingRepository listingRepository,
			ListingInputValidationService inputValidationService,
			ListingRelevanceScoringService scoringService) {
		this.listingRepository = listingRepository;
		this.inputValidationService = inputValidationService;
		this.scoringService = scoringService;
	}

	public ListingSearchPage search(ListingSearchCriteria criteria) {
		inputValidationService.validate(criteria);

		long totalResults = listingRepository.countCandidates(criteria);
		List<ListingSearchResult> pageResults = listingRepository.findPage(criteria).stream()
				.map(listing -> new ListingSearchResult(
						ListingResponse.from(listing), 
						scoringService.score(listing, criteria.targetBudget())
					)
				)
				.toList();
		int totalPages = (int) ((totalResults + criteria.pageSize() - 1L) / criteria.pageSize());
		return new ListingSearchPage(pageResults, criteria.page(), criteria.pageSize(), totalResults, totalPages);
	}

	public ListingFilterOptions filterOptions() {
		return listingRepository.findFilterOptions();
	}
}
