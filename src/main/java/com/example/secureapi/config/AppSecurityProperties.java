package com.example.secureapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;

/**
 * Binds credentials from environment (12-factor: no secrets in code).
 * Production must set {@code API_USERNAME} and {@code API_PASSWORD} (delegating-encoded).
 */
@ConfigurationProperties(prefix = "app.security")
@Validated
public record AppSecurityProperties(
		@NotBlank String apiUsername,
		@NotBlank String apiPassword
) {
}
