package com.example.secureapi.service;

import com.example.secureapi.api.dto.CreateResourceRequest;
import com.example.secureapi.api.dto.ResourceResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Application service port (Dependency Inversion / SOLID).
 */
public interface ResourceService {

	ResourceResponse create(CreateResourceRequest request);

	ResourceResponse getById(UUID id);

	Page<ResourceResponse> list(Pageable pageable);
}
