package com.example.secureapi.api;

import com.example.secureapi.api.dto.CreateResourceRequest;
import com.example.secureapi.api.dto.ResourceResponse;
import com.example.secureapi.service.ResourceService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST adapter — thin controller (Single Responsibility). No business rules here.
 */
@RestController
@RequestMapping("/api/v1/resources")
public class ResourceController {

	private final ResourceService resourceService;

	public ResourceController(ResourceService resourceService) {
		this.resourceService = resourceService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ResourceResponse create(@Valid @RequestBody CreateResourceRequest request) {
		return resourceService.create(request);
	}

	@GetMapping("/{id}")
	public ResourceResponse getById(@PathVariable UUID id) {
		return resourceService.getById(id);
	}

	@GetMapping
	public Page<ResourceResponse> list(Pageable pageable) {
		return resourceService.list(pageable);
	}
}
