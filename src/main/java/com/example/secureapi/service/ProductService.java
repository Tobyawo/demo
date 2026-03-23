package com.example.secureapi.service;

import com.example.secureapi.api.product.dto.ProductCreateRequest;
import com.example.secureapi.api.product.dto.ProductPatchRequest;
import com.example.secureapi.api.product.dto.ProductReplaceRequest;
import com.example.secureapi.api.product.dto.ProductResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

	Page<ProductResponse> list(String category, String keyword, Boolean activeOnly, Pageable pageable);

	ProductResponse getById(Long id);

	ProductResponse getBySku(String sku);

	long countActiveInCategory(String category);

	ProductResponse create(ProductCreateRequest request);

	ProductResponse replace(Long id, ProductReplaceRequest request);

	ProductResponse patch(Long id, ProductPatchRequest request);

	void delete(Long id);

	boolean existsById(Long id);
}
