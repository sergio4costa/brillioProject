package com.brillio.controller;

import com.brillio.dto.ListingSearchCriteria;
import com.brillio.dto.ListingSearchPage;
import com.brillio.service.ListingSearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/listings")
public class ListingController {
	private final ListingSearchService listingSearchService;

	public ListingController(ListingSearchService listingSearchService) {
		this.listingSearchService = listingSearchService;
	}

	@GetMapping
	public ListingSearchPage search(
			@RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
			@RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
			@RequestParam(name = "minBedrooms", required = false) Integer minBedrooms,
			@RequestParam(name = "city", required = false) String city,
			@RequestParam(name = "keyword", required = false) String keyword,
			@RequestParam(name = "targetBudget") BigDecimal targetBudget,
			@RequestParam(name = "page") int page,
			@RequestParam(name = "pageSize") int pageSize
		) {
		return listingSearchService.search(new ListingSearchCriteria(
				minPrice, maxPrice, minBedrooms, city, keyword, targetBudget, page, pageSize));
	}
}