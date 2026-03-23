package com.example.secureapi.api.dto;

import com.example.secureapi.domain.SecureResource;

import java.time.Instant;
import java.util.UUID;

public record ResourceResponse(
		UUID id,
		String name,
		String description,
		Instant createdAt
) {
	public static ResourceResponse from(SecureResource entity) {
		return new ResourceResponse(
				entity.getId(),
				entity.getName(),
				entity.getDescription(),
				entity.getCreatedAt()
		);
	}
}
