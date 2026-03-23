package com.example.secureapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Central API limits (12-factor: tune via env / YAML without code changes).
 * Used by services to enforce max lengths consistently with {@code application.yml}.
 */
@ConfigurationProperties(prefix = "app.api")
@Validated
public record AppApiProperties(
		@NotNull @Valid Resource resource,
		@NotNull @Valid Product product,
		@NotNull @Valid Query query
) {

	public record Resource(
			@Positive @Max(500) int maxNameLength,
			@Positive @Max(20_000) int maxDescriptionLength
	) {
	}

	public record Product(
			@Positive @Max(500) int maxNameLength,
			@Positive @Max(200) int maxSkuLength,
			@Positive @Max(200) int maxCategoryLength
	) {
	}

	public record Query(
			@Positive @Max(200) int maxKeywordLength,
			@Positive @Max(200) int maxCategoryLength
	) {
	}
}
