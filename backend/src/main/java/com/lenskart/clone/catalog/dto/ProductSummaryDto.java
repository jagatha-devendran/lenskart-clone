package com.lenskart.clone.catalog.dto;

import com.lenskart.clone.catalog.entity.Product;
import java.math.BigDecimal;

public record ProductSummaryDto(
        Long id,
        String brandName,
        Long categoryId,
        String title,
        String description,
        String classification,
        String frameType,
        String frameShape,
        String frameSizeLabel,
        String gender,
        BigDecimal mrp,
        BigDecimal price,
        BigDecimal rating,
        Integer ratingCount,
        String imageUrl,
        String glbUrl,
        boolean inStock
) {
    public static ProductSummaryDto from(Product p, boolean inStock) {
        return new ProductSummaryDto(
                p.getId(),
                p.getBrand().getName(),
                p.getCategory().getId(),
                p.getTitle(),
                p.getDescription(),
                p.getClassification(),
                p.getFrameType(),
                p.getFrameShape(),
                p.getFrameSizeLabel(),
                p.getGender(),
                p.getMrp(),
                p.getPrice(),
                p.getRating(),
                p.getRatingCount(),
                p.getImageUrl(),
                p.getGlbUrl(),
                inStock
        );
    }
}
