package com.example.secureapi.service;

import com.example.secureapi.api.dto.CreateResourceRequest;
import com.example.secureapi.api.dto.ResourceResponse;
import com.example.secureapi.config.ApiInputConstraints;
import com.example.secureapi.domain.SecureResource;
import com.example.secureapi.exception.ResourceNotFoundException;
import com.example.secureapi.repository.SecureResourceRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResourceServiceImplTest {

	@Mock
	private SecureResourceRepository repository;

	@Mock
	private ApiInputConstraints constraints;

	@InjectMocks
	private ResourceServiceImpl service;

	@Test
	void create_stripsInput_validatesAndSaves() {
		var request = new CreateResourceRequest("  demo  ", "  hello  ");
		when(repository.save(any(SecureResource.class))).thenAnswer(inv -> inv.getArgument(0));

		ResourceResponse response = service.create(request);

		assertThat(response.name()).isEqualTo("demo");
		assertThat(response.description()).isEqualTo("hello");
		verify(constraints).validateResourceName("demo");
		verify(constraints).validateResourceDescription("hello");
		ArgumentCaptor<SecureResource> cap = ArgumentCaptor.forClass(SecureResource.class);
		verify(repository).save(cap.capture());
		assertThat(cap.getValue().getName()).isEqualTo("demo");
		assertThat(cap.getValue().getDescription()).isEqualTo("hello");
	}

	@Test
	void create_nullDescription_passesNullToValidator() {
		var request = new CreateResourceRequest("x", null);
		when(repository.save(any(SecureResource.class))).thenAnswer(inv -> inv.getArgument(0));

		service.create(request);

		verify(constraints).validateResourceDescription(null);
	}

	@Test
	void getById_found_returnsResponse() {
		UUID id = UUID.randomUUID();
		var entity = new SecureResource("n", "d");
		when(repository.findById(id)).thenReturn(Optional.of(entity));

		ResourceResponse r = service.getById(id);

		assertThat(r.name()).isEqualTo("n");
		assertThat(r.description()).isEqualTo("d");
	}

	@Test
	void getById_missing_throws() {
		UUID id = UUID.randomUUID();
		when(repository.findById(id)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.getById(id)).isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void list_delegatesToRepository() {
		Pageable pageable = PageRequest.of(0, 5);
		var entity = new SecureResource("a", null);
		Page<SecureResource> page = new PageImpl<>(List.of(entity));
		when(repository.findAllByOrderByCreatedAtDesc(eq(pageable))).thenReturn(page);

		Page<ResourceResponse> result = service.list(pageable);

		assertThat(result.getContent()).hasSize(1);
		assertThat(result.getContent().getFirst().name()).isEqualTo("a");
	}
}
