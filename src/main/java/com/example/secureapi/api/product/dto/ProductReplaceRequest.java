package com.example.secureapi.api.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** PUT body — max lengths from {@link com.example.secureapi.config.AppApiProperties}. */
public record ProductReplaceRequest(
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
