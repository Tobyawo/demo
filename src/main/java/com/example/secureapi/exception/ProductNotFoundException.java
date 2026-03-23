package com.example.secureapi.exception;

public class ProductNotFoundException extends RuntimeException {

	public ProductNotFoundException(Long id) {
		super("Product not found");
	}

	public ProductNotFoundException(String sku) {
		super("Product not found");
	}
}
