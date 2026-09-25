package com.brillio.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
@EnableConfigurationProperties(ListingSearchProperties.class)
public class ListingSearchConfiguration {
	@Bean
	Clock listingSearchClock() {
		return Clock.systemUTC();
	}
}