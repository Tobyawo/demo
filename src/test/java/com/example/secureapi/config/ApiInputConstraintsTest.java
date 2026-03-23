package com.example.secureapi.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pure unit tests — no Spring, no mocks; {@link AppApiProperties} is a simple immutable record.
 */
class ApiInputConstraintsTest {

	private ApiInputConstraints constraints;

	@BeforeEach
	void setUp() {
		var api = new AppApiProperties(
				new AppApiProperties.Resource(10, 100),
				new AppApiProperties.Product(20, 8, 12),
				new AppApiProperties.Query(15, 12));
		constraints = new ApiInputConstraints(api);
	}

	@Test
	void resourceName_withinLimit_ok() {
		assertThatCode(() -> constraints.validateResourceName("1234567890")).doesNotThrowAnyException();
	}

	@Test
	void resourceName_exceedsLimit_throws() {
		assertThatThrownBy(() -> constraints.validateResourceName("12345678901"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("name")
				.hasMessageContaining("10");
	}

	@Test
	void resourceDescription_null_ok() {
		assertThatCode(() -> constraints.validateResourceDescription(null)).doesNotThrowAnyException();
	}

	@Test
	void resourceDescription_exceedsLimit_throws() {
		assertThatThrownBy(() -> constraints.validateResourceDescription("x".repeat(101)))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("description");
	}

	@Test
	void productSku_exceedsLimit_throws() {
		assertThatThrownBy(() -> constraints.validateProductSku("123456789"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("sku");
	}

	@Test
	void queryCategory_exceedsLimit_throws() {
		assertThatThrownBy(() -> constraints.validateQueryCategory("1234567890123"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("category");
	}

	@Test
	void searchKeyword_exceedsLimit_throws() {
		assertThatThrownBy(() -> constraints.validateSearchKeyword("1234567890123456"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("keyword");
	}
}
