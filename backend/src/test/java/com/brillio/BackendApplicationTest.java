package com.brillio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class BackendApplicationTest {
	@Test
	void startsAsNonWebApplicationWithTestProfile() {
		assertDoesNotThrow(() -> BackendApplication.main(new String[]{
				"--spring.main.web-application-type=none",
				"--spring.profiles.active=test",
				"--spring.datasource.url=jdbc:sqlite::memory:",
				"--spring.datasource.hikari.maximum-pool-size=1",
				"--spring.main.banner-mode=off"}));
	}
}