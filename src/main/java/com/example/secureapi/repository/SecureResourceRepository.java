package com.example.secureapi.repository;

import com.example.secureapi.domain.SecureResource;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SecureResourceRepository extends JpaRepository<SecureResource, UUID> {

	Page<SecureResource> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
