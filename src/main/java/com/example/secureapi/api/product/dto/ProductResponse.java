package com.example.secureapi.api.product.dto;

import com.example.secureapi.domain.Product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
		Long id,
		String name,
		String sku,
		String category,
		BigDecimal price,
		boolean active,
		Instant createdAt
) {
	public static ProductResponse from(Product p) {
		return new ProductResponse(
				p.getId(),
				p.getName(),
				p.getSku(),
				p.getCategory(),
				p.getPrice(),
				p.isActive(),
				p.getCreatedAt()
		);
	}
}
