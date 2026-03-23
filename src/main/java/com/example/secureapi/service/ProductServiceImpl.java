package com.example.secureapi.service;

import com.example.secureapi.api.product.dto.ProductCreateRequest;
import com.example.secureapi.api.product.dto.ProductPatchRequest;
import com.example.secureapi.api.product.dto.ProductReplaceRequest;
import com.example.secureapi.api.product.dto.ProductResponse;
import com.example.secureapi.domain.Product;
import com.example.secureapi.exception.ProductNotFoundException;
import com.example.secureapi.config.ApiInputConstraints;
import com.example.secureapi.repository.ProductRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;
	private final ApiInputConstraints constraints;

	public ProductServiceImpl(ProductRepository productRepository, ApiInputConstraints constraints) {
		this.productRepository = productRepository;
		this.constraints = constraints;
	}

	@Override
	public Page<ProductResponse> list(String category, String keyword, Boolean activeOnly, Pageable pageable) {
		if (StringUtils.hasText(category)) {
			return productRepository.findActiveProductsByCategoryIgnoreCase(category.strip(), pageable)
					.map(ProductResponse::from);
		}
		if (StringUtils.hasText(keyword)) {
			return productRepository.searchByKeyword(keyword.strip(), activeOnly, pageable)
					.map(ProductResponse::from);
		}
		return productRepository.findAll(pageable).map(ProductResponse::from);
	}

	@Override
	public ProductResponse getById(Long id) {
		return productRepository.findById(id)
				.map(ProductResponse::from)
				.orElseThrow(() -> new ProductNotFoundException(id));
	}

	@Override
	public ProductResponse getBySku(String sku) {
		var s = sku.strip();
		constraints.validateProductSku(s);
		return productRepository.findBySkuIgnoreCase(s)
				.map(ProductResponse::from)
				.orElseThrow(() -> new ProductNotFoundException(s));
	}

	@Override
	public long countActiveInCategory(String category) {
		constraints.validateQueryCategory(category);
		return productRepository.countActiveNativeByCategory(category);
	}

	@Override
	@Transactional
	public ProductResponse create(ProductCreateRequest request) {
		var name = request.name().strip();
		var sku = request.sku().strip();
		var category = request.category().strip();
		constraints.validateProductName(name);
		constraints.validateProductSku(sku);
		constraints.validateProductCategory(category);
		var entity = new Product(
				name,
				sku,
				category,
				request.price(),
				request.active());
		return ProductResponse.from(productRepository.save(entity));
	}

	@Override
	@Transactional
	public ProductResponse replace(Long id, ProductReplaceRequest request) {
		var entity = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
		var name = request.name().strip();
		var sku = request.sku().strip();
		var category = request.category().strip();
		constraints.validateProductName(name);
		constraints.validateProductSku(sku);
		constraints.validateProductCategory(category);
		entity.setName(name);
		entity.setSku(sku);
		entity.setCategory(category);
		entity.setPrice(request.price());
		entity.setActive(request.active());
		return ProductResponse.from(entity);
	}

	@Override
	@Transactional
	public ProductResponse patch(Long id, ProductPatchRequest request) {
		var entity = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
		if (request.name() != null) {
			var name = request.name().strip();
			constraints.validateProductName(name);
			entity.setName(name);
		}
		if (request.sku() != null) {
			var sku = request.sku().strip();
			constraints.validateProductSku(sku);
			entity.setSku(sku);
		}
		if (request.category() != null) {
			var category = request.category().strip();
			constraints.validateProductCategory(category);
			entity.setCategory(category);
		}
		if (request.price() != null) {
			entity.setPrice(request.price());
		}
		if (request.active() != null) {
			entity.setActive(request.active());
		}
		return ProductResponse.from(entity);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		if (!productRepository.existsById(id)) {
			throw new ProductNotFoundException(id);
		}
		productRepository.deleteById(id);
	}

	@Override
	public boolean existsById(Long id) {
		return productRepository.existsById(id);
	}
}
