package com.productorder.app.repository;

import com.productorder.app.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Active products for public listing
    List<Product> findByEnabledTrue();

    // Active products by category for public listing
    List<Product> findByCategoryIdAndEnabledTrue(Long categoryId);

    // All products by category (admin use)
    List<Product> findByCategoryId(Long categoryId);

    // Check if any product references this category (before deletion)
    @Query("SELECT COUNT(p) > 0 FROM Product p WHERE p.category.id = :categoryId")
    boolean existsByCategoryId(@Param("categoryId") Long categoryId);
}
