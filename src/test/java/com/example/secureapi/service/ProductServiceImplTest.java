package com.example.secureapi.service;

import com.example.secureapi.api.product.dto.ProductCreateRequest;
import com.example.secureapi.api.product.dto.ProductPatchRequest;
import com.example.secureapi.api.product.dto.ProductReplaceRequest;
import com.example.secureapi.api.product.dto.ProductResponse;
import com.example.secureapi.config.ApiInputConstraints;
import com.example.secureapi.domain.Product;
import com.example.secureapi.exception.ProductNotFoundException;
import com.example.secureapi.repository.ProductRepository;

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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

	@Mock
	private ProductRepository productRepository;

	@Mock
	private ApiInputConstraints constraints;

	@InjectMocks
	private ProductServiceImpl service;

	@Test
	void getBySku_validates_strips_andReturnsProduct() {
		when(productRepository.findBySkuIgnoreCase("ABC")).thenAnswer(inv -> {
			var p = new Product("Book", "ABC", "cat", new BigDecimal("9.99"), true);
			return Optional.of(p);
		});

		ProductResponse r = service.getBySku("  ABC  ");

		assertThat(r.sku()).isEqualTo("ABC");
		verify(constraints).validateProductSku("ABC");
		verify(productRepository).findBySkuIgnoreCase("ABC");
	}

	@Test
	void getBySku_notFound_throws() {
		when(productRepository.findBySkuIgnoreCase("x")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.getBySku("x")).isInstanceOf(ProductNotFoundException.class);
	}

	@Test
	void countActiveInCategory_validatesAndQueries() {
		when(productRepository.countActiveNativeByCategory("books")).thenReturn(3L);

		long n = service.countActiveInCategory("books");

		assertThat(n).isEqualTo(3L);
		verify(constraints).validateQueryCategory("books");
	}

	@Test
	void create_validates_saves_returnsResponse() {
		var req = new ProductCreateRequest("  Name  ", "  sku-1  ", "  c  ", new BigDecimal("1.50"), true);
		when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

		ProductResponse r = service.create(req);

		assertThat(r.name()).isEqualTo("Name");
		assertThat(r.sku()).isEqualTo("sku-1");
		assertThat(r.category()).isEqualTo("c");
		verify(constraints).validateProductName("Name");
		verify(constraints).validateProductSku("sku-1");
		verify(constraints).validateProductCategory("c");
		ArgumentCaptor<Product> cap = ArgumentCaptor.forClass(Product.class);
		verify(productRepository).save(cap.capture());
		assertThat(cap.getValue().getPrice()).isEqualByComparingTo("1.50");
	}

	@Test
	void list_withCategory_usesCategoryQuery_noKeywordValidationInService() {
		Pageable pageable = PageRequest.of(0, 10);
		var p = new Product("x", "s", "books", BigDecimal.ONE, true);
		when(productRepository.findActiveProductsByCategoryIgnoreCase(eq("books"), eq(pageable)))
				.thenReturn(new PageImpl<>(List.of(p)));

		Page<ProductResponse> page = service.list(" books ", null, null, pageable);

		assertThat(page.getContent()).hasSize(1);
		verify(productRepository).findActiveProductsByCategoryIgnoreCase("books", pageable);
		verifyNoInteractions(constraints);
	}

	@Test
	void list_withKeyword_usesSearch() {
		Pageable pageable = PageRequest.of(0, 10);
		when(productRepository.searchByKeyword(eq("foo"), isNull(), eq(pageable)))
				.thenReturn(Page.empty(pageable));

		service.list(null, " foo ", null, pageable);

		verify(productRepository).searchByKeyword("foo", null, pageable);
	}

	@Test
	void replace_updatesEntity_whenFound() {
		var existing = new Product("old", "old-sku", "old-cat", BigDecimal.ONE, false);
		when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
		var req = new ProductReplaceRequest("N", "S", "C", new BigDecimal("2.00"), true);

		ProductResponse r = service.replace(1L, req);

		assertThat(r.name()).isEqualTo("N");
		assertThat(existing.getSku()).isEqualTo("S");
		verify(constraints).validateProductName("N");
		verify(constraints).validateProductSku("S");
		verify(constraints).validateProductCategory("C");
	}

	@Test
	void patch_partial_updates_onlyProvidedFields() {
		var existing = new Product("n", "s", "c", BigDecimal.ONE, true);
		when(productRepository.findById(5L)).thenReturn(Optional.of(existing));

		service.patch(5L, new ProductPatchRequest(null, "new-sku", null, null, null));

		assertThat(existing.getSku()).isEqualTo("new-sku");
		assertThat(existing.getName()).isEqualTo("n");
		verify(constraints).validateProductSku("new-sku");
		verify(constraints, never()).validateProductName(anyString());
		verify(constraints, never()).validateProductCategory(anyString());
	}

	@Test
	void delete_whenMissing_throws() {
		when(productRepository.existsById(9L)).thenReturn(false);

		assertThatThrownBy(() -> service.delete(9L)).isInstanceOf(ProductNotFoundException.class);
	}
}
