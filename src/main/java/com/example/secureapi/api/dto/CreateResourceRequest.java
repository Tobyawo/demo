package com.example.secureapi.api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Input DTO — max lengths enforced via {@link com.example.secureapi.config.AppApiProperties} in the service layer.
 */
public record CreateResourceRequest(
		@NotBlank
		String name,

		String description
) {
}
