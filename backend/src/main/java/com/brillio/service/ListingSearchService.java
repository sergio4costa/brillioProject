package com.brillio.service;

import com.brillio.dto.ListingSearchCriteria;
import com.brillio.dto.ListingSearchPage;
import com.brillio.dto.ListingSearchResult;
import com.brillio.dto.ListingResponse;
import com.brillio.repository.ListingRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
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

		List<ListingSearchResult> rankedResults = listingRepository.findCandidates(criteria).stream()
				.map(listing -> new ListingSearchResult(
						ListingResponse.from(listing), 
						scoringService.score(listing, criteria.targetBudget())
					)
				)
				.sorted(Comparator
						.comparingDouble((ListingSearchResult result) -> result.relevanceScore()).reversed()
						.thenComparing(result -> result.listing().listedDate(),
								Comparator.nullsLast(Comparator.reverseOrder()))
						.thenComparing(result -> result.listing().source())
						.thenComparing(result -> result.listing().id()))
				.toList();
		
		long totalResults = rankedResults.size();
		int totalPages = (int) ((totalResults + criteria.pageSize() - 1L) / criteria.pageSize());
		long start = (long) (criteria.page() - 1) * criteria.pageSize();
		
		List<ListingSearchResult> pageResults = start >= totalResults
				? List.of()
				: List.copyOf(
					rankedResults.subList((int) start,
					(int) Math.min(start + criteria.pageSize(), 
					totalResults
				)
			)
		);
		return new ListingSearchPage(pageResults, criteria.page(), criteria.pageSize(), totalResults, totalPages);
	}
}
