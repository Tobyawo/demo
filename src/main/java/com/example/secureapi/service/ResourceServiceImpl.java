package com.example.secureapi.service;

import com.example.secureapi.api.dto.CreateResourceRequest;
import com.example.secureapi.api.dto.ResourceResponse;
import com.example.secureapi.domain.SecureResource;
import com.example.secureapi.exception.ResourceNotFoundException;
import com.example.secureapi.config.ApiInputConstraints;
import com.example.secureapi.repository.SecureResourceRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ResourceServiceImpl implements ResourceService {

	private final SecureResourceRepository repository;
	private final ApiInputConstraints constraints;

	public ResourceServiceImpl(SecureResourceRepository repository, ApiInputConstraints constraints) {
		this.repository = repository;
		this.constraints = constraints;
	}

	@Override
	@Transactional
	public ResourceResponse create(CreateResourceRequest request) {
		var trimmedName = request.name().strip();
		var desc = request.description() == null ? null : request.description().strip();
		constraints.validateResourceName(trimmedName);
		constraints.validateResourceDescription(desc);
		var entity = new SecureResource(trimmedName, desc);
		var saved = repository.save(entity);
		return ResourceResponse.from(saved);
	}

	@Override
	public ResourceResponse getById(UUID id) {
		return repository.findById(id)
				.map(ResourceResponse::from)
				.orElseThrow(() -> new ResourceNotFoundException(id));
	}

	@Override
	public Page<ResourceResponse> list(Pageable pageable) {
		return repository.findAllByOrderByCreatedAtDesc(pageable)
				.map(ResourceResponse::from);
	}
}
