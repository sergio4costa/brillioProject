export interface Listing {
  readonly id: string
  readonly source: string
  readonly address: string
  readonly city: string
  readonly state: string
  readonly zip: string
  readonly price: number | null
  readonly bedrooms: number | null
  readonly bathrooms: number | null
  readonly sqft: number | null
  readonly listedDate: string | null
  readonly status: string
  readonly description: string
}

export interface ListingSearchResult {
  readonly listing: Listing
  readonly relevanceScore: number
}

export interface ListingSearchPage {
  readonly results: readonly ListingSearchResult[]
  readonly page: number
  readonly pageSize: number
  readonly totalResults: number
  readonly totalPages: number
}

export type ListingSortField = 'ids' | 'address' | 'location' | 'price' | 'details' | 'status' | 'relevance'

export type SortDirection = 'asc' | 'desc'

export interface ListingSearchFilters {
  readonly minPrice: string
  readonly maxPrice: string
  readonly minBedrooms: string
  readonly city: string
  readonly keyword: string
  readonly targetBudget: string
  readonly pageSize: number
}