package com.example.secureapi.api.product.dto;

import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

/**
 * PATCH body — every field optional; {@code null} means "leave unchanged".
 * Max lengths enforced in service via {@link com.example.secureapi.config.AppApiProperties}.
 */
public record ProductPatchRequest(
		String name,

		String sku,

		String category,

		@DecimalMin(value = "0.0", inclusive = false)
		BigDecimal price,

		Boolean active
) {
}
