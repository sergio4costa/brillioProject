package com.brillio.controller;

import com.brillio.dto.ListingSearchCriteria;
import com.brillio.dto.ListingSearchPage;
import com.brillio.dto.ListingFilterOptions;
import com.brillio.dto.ListingSortField;
import com.brillio.dto.SortDirection;
import com.brillio.dto.ListingCreateRequest;
import com.brillio.dto.ListingResponse;
import com.brillio.service.ListingSearchService;
import com.brillio.service.ListingService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/listings")
public class ListingController {
	private final ListingSearchService listingSearchService;
	private final ListingService listingService;

	public ListingController(ListingSearchService listingSearchService, ListingService listingService) {
		this.listingSearchService = listingSearchService;
		this.listingService = listingService;
	}

	@GetMapping
	public ListingSearchPage search(
			@RequestParam(name = ListingSearchParameterNames.MIN_PRICE, required = false) BigDecimal minPrice,
			@RequestParam(name = ListingSearchParameterNames.MAX_PRICE, required = false) BigDecimal maxPrice,
			@RequestParam(name = ListingSearchParameterNames.MIN_BEDROOMS, required = false) Integer minBedrooms,
			@RequestParam(name = ListingSearchParameterNames.CITY, required = false) String city,
			@RequestParam(name = ListingSearchParameterNames.KEYWORD, required = false) String keyword,
			@RequestParam(name = ListingSearchParameterNames.TARGET_BUDGET) BigDecimal targetBudget,
			@RequestParam(name = ListingSearchParameterNames.PAGE) int page,
			@RequestParam(name = ListingSearchParameterNames.PAGE_SIZE) int pageSize,
			@RequestParam(name = ListingSearchParameterNames.SORT_BY, defaultValue = "RELEVANCE")
					ListingSortField sortBy,
			@RequestParam(name = ListingSearchParameterNames.SORT_DIRECTION, defaultValue = "DESC")
					SortDirection sortDirection
		) {
		return listingSearchService.search(new ListingSearchCriteria(
				minPrice, maxPrice, minBedrooms, city, keyword, targetBudget, page, pageSize, sortBy, sortDirection));
	}

	@GetMapping("/filter-options")
	public ListingFilterOptions filterOptions() {
		return listingSearchService.filterOptions();
	}

	@GetMapping("/{source}/{id}")
	public ListingResponse findBySourceAndId(
			@PathVariable String source,
			@PathVariable String id) {
		return listingService.findBySourceAndId(source, id);
	}
	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ListingResponse create(@RequestBody ListingCreateRequest request) {
		return listingService.create(request);
	}
	
}