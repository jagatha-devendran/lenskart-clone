package com.lenskart.clone.catalog.repository;

import com.lenskart.clone.catalog.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    List<ProductImage> findByProductIdOrderByPositionAscIdAsc(Long productId);
}
