package com.example.secureapi.api.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** POST body — string max lengths enforced via {@link com.example.secureapi.config.AppApiProperties}. */
public record ProductCreateRequest(
		@NotBlank
		String name,

		@NotBlank
		String sku,

		@NotBlank
		String category,

		@NotNull
		@DecimalMin(value = "0.0", inclusive = false)
		BigDecimal price,

		boolean active
) {
}
