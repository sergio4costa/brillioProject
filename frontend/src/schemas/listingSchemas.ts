import { z } from 'zod';

const listingSchema = z.object({
  id: z.string(),
  source: z.string(),
  address: z.string(),
  city: z.string(),
  state: z.string(),
  zip: z.string(),
  price: z.number().nullable(),
  bedrooms: z.number().nullable(),
  bathrooms: z.number().nullable(),
  sqft: z.number().nullable(),
  listedDate: z.string().nullable(),
  status: z.string(),
  description: z.string(),
});

const listingSearchPageSchema = z.object({
  results: z.array(
    z.object({
      listing: listingSchema,
      relevanceScore: z.number(),
    }),
  ),
  page: z.number(),
  pageSize: z.number(),
  totalResults: z.number(),
  totalPages: z.number(),
});

export { listingSearchPageSchema };
