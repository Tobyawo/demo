package com.example.secureapi.exception;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(UUID id) {
		super("Resource not found");
	}
}
