package com.example.secureapi.repository;

import com.example.secureapi.domain.Product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

	/**
	 * Derived query — Spring Data builds the implementation from the method name.
	 */
	Optional<Product> findBySkuIgnoreCase(String sku);

	/**
	 * Custom JPQL: active products in a category, paged and ordered.
	 */
	@Query("""
			SELECT p FROM Product p
			WHERE p.active = true AND LOWER(p.category) = LOWER(:category)
			ORDER BY p.name ASC
			""")
	Page<Product> findActiveProductsByCategoryIgnoreCase(@Param("category") String category, Pageable pageable);

	/**
	 * Custom JPQL: search name OR sku (case-insensitive). {@code active} null = no filter.
	 */
	@Query("""
			SELECT p FROM Product p
			WHERE (
				LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
				OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :keyword, '%'))
			)
			AND (:active IS NULL OR p.active = :active)
			ORDER BY p.createdAt DESC
			""")
	Page<Product> searchByKeyword(
			@Param("keyword") String keyword,
			@Param("active") Boolean active,
			Pageable pageable);

	/**
	 * Native query example (use when JPQL is awkward or for DB-specific SQL).
	 */
	@Query(value = "SELECT COUNT(*) FROM products WHERE category = :category AND active = true", nativeQuery = true)
	long countActiveNativeByCategory(@Param("category") String category);
}
