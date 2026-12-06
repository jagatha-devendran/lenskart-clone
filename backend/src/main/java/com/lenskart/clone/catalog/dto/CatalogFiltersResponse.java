package com.lenskart.clone.catalog.dto;

import java.math.BigDecimal;
import java.util.List;

public record CatalogFiltersResponse(
        List<BrandItem> brands,
        List<PriceBucketItem> priceBuckets,
        List<AttributeGroup> attributes
) {
    public record BrandItem(Long id, String name) {
    }

    public record PriceBucketItem(String id, String label, BigDecimal minPrice, BigDecimal maxPrice) {
    }

    public record AttributeGroup(String filterId, List<AttributeOption> options) {
    }

    public record AttributeOption(String optionId, String title, String matchValue) {
    }
}
