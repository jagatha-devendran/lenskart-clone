package com.lenskart.clone.catalog.dto;

import com.lenskart.clone.catalog.entity.ProductVariant;
import java.math.BigDecimal;

public record ProductVariantDto(
        Long id,
        String sku,
        String colour,
        String sizeLabel,
        Integer stock,
        BigDecimal mrp,
        BigDecimal price
) {
    public static ProductVariantDto from(ProductVariant v) {
        return new ProductVariantDto(
                v.getId(),
                v.getSku(),
                v.getColour(),
                v.getSizeLabel(),
                v.getStock(),
                v.getMrp(),
                v.getPrice()
        );
    }
}
