package com.example.secureapi.api.product;

import com.example.secureapi.api.product.dto.ProductCreateRequest;
import com.example.secureapi.api.product.dto.ProductPatchRequest;
import com.example.secureapi.api.product.dto.ProductReplaceRequest;
import com.example.secureapi.api.product.dto.ProductResponse;
import com.example.secureapi.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reference REST controller: HTTP verbs, {@link PathVariable}, {@link RequestParam}, {@link RequestBody},
 * {@link Valid} / {@link Validated}.
 */
@RestController
@RequestMapping("/api/v2/products")
@Validated
public class ProductController {

	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	/**
	 * GET collection — {@link RequestParam} query parameters + {@link Pageable} (page, size, sort).
	 * <ul>
	 *   <li>{@code ?category=books} — uses custom JPQL {@code findActiveProductsByCategoryIgnoreCase}</li>
	 *   <li>{@code ?keyword=foo&activeOnly=true} — uses custom JPQL {@code searchByKeyword}</li>
	 *   <li>neither — full list (paged)</li>
	 * </ul>
	 */
	@GetMapping
	public Page<ProductResponse> list(
			@RequestParam(required = false) String category,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Boolean activeOnly,
			@PageableDefault(size = 20, sort = "id") Pageable pageable) {
		return productService.list(category, keyword, activeOnly, pageable);
	}

	/**
	 * GET — {@link PathVariable} primary key.
	 */
	@GetMapping("/{id}")
	public ProductResponse getById(@PathVariable Long id) {
		return productService.getById(id);
	}

	/**
	 * GET — {@link PathVariable} for a business key (SKU). Shows multi-segment paths.
	 */
	@GetMapping("/by-sku/{sku}")
	public ProductResponse getBySku(@PathVariable String sku) {
		return productService.getBySku(sku);
	}

	/**
	 * GET — example of validated query param + custom repository (native count).
	 */
	@GetMapping("/stats/active-count")
	public ActiveCountResponse countActiveInCategory(
			@RequestParam String category) {
		long count = productService.countActiveInCategory(category);
		return new ActiveCountResponse(category, count);
	}

	public record ActiveCountResponse(String category, long activeCount) {
	}

	/**
	 * POST — {@link RequestBody} + {@link Valid} (Bean Validation on the DTO).
	 */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ProductResponse create(@Valid @RequestBody ProductCreateRequest request) {
		return productService.create(request);
	}

	/**
	 * PUT — {@link PathVariable} + {@link RequestBody} + {@link Valid} (full replacement).
	 */
	@PutMapping("/{id}")
	public ProductResponse replace(
			@PathVariable Long id,
			@Valid @RequestBody ProductReplaceRequest request) {
		return productService.replace(id, request);
	}

	/**
	 * PATCH — {@link PathVariable} + partial body; {@link Valid} runs only on non-null fields present in JSON.
	 */
	@PatchMapping("/{id}")
	public ProductResponse patch(
			@PathVariable Long id,
			@Valid @RequestBody ProductPatchRequest request) {
		return productService.patch(id, request);
	}

	/**
	 * DELETE — {@link PathVariable} only.
	 */
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		productService.delete(id);
	}

	/**
	 * HEAD — same URI as GET by id; no body; useful for existence / caching proxies.
	 */
	@RequestMapping(method = RequestMethod.HEAD, value = "/{id}")
	public ResponseEntity<Void> headById(@PathVariable Long id) {
		if (productService.existsById(id)) {
			return ResponseEntity.ok().build();
		}
		return ResponseEntity.notFound().build();
	}

	/**
	 * OPTIONS — advertises allowed methods (browsers / API clients).
	 */
	@RequestMapping(method = RequestMethod.OPTIONS, value = { "", "/{id}" })
	public ResponseEntity<Void> options() {
		return ResponseEntity.ok()
				.allow(
						HttpMethod.GET,
						HttpMethod.POST,
						HttpMethod.PUT,
						HttpMethod.PATCH,
						HttpMethod.DELETE,
						HttpMethod.HEAD,
						HttpMethod.OPTIONS)
				.build();
	}
}
