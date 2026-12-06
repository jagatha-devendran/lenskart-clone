package com.lenskart.clone.catalog.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductDetailResponse(
        Long id,
        String brandName,
        Long categoryId,
        String title,
        String description,
        String classification,
        String type,
        String frameShape,
        String frameType,
        String frameMaterial,
        String frameColour,
        String frameSizeLabel,
        String gender,
        boolean isPlano,
        BigDecimal mrp,
        BigDecimal price,
        BigDecimal rating,
        Integer ratingCount,
        String imageUrl,
        String glbUrl,
        String clUsage,
        String clDisposableType,
        String clPackaging,
        List<String> images,
        List<ProductVariantDto> variants,
        List<String> powerTypes
) {
}
