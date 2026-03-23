package com.example.secureapi.config;

import org.springframework.stereotype.Component;

/**
 * Enforces {@link AppApiProperties} limits in the service layer (single place for rules).
 */
@Component
public class ApiInputConstraints {

	private final AppApiProperties api;

	public ApiInputConstraints(AppApiProperties api) {
		this.api = api;
	}

	public void requireMaxLength(String value, int max, String field) {
		if (value != null && value.length() > max) {
			throw new IllegalArgumentException(field + " must be at most " + max + " characters");
		}
	}

	public void validateResourceName(String name) {
		requireMaxLength(name, api.resource().maxNameLength(), "name");
	}

	public void validateResourceDescription(String description) {
		if (description != null) {
			requireMaxLength(description, api.resource().maxDescriptionLength(), "description");
		}
	}

	public void validateProductName(String name) {
		requireMaxLength(name, api.product().maxNameLength(), "name");
	}

	public void validateProductSku(String sku) {
		requireMaxLength(sku, api.product().maxSkuLength(), "sku");
	}

	public void validateProductCategory(String category) {
		requireMaxLength(category, api.product().maxCategoryLength(), "category");
	}

	public void validateSearchKeyword(String keyword) {
		requireMaxLength(keyword, api.query().maxKeywordLength(), "keyword");
	}

	public void validateQueryCategory(String category) {
		requireMaxLength(category, api.query().maxCategoryLength(), "category");
	}
}
