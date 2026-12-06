package com.lenskart.clone.catalog.dto;

import java.math.BigDecimal;
import java.util.List;

public record LensPackageDto(
        String id,
        String name,
        String powerType,
        String frameType,
        BigDecimal price,
        BigDecimal mrp,
        String description,
        Short warrantyMonths,
        List<String> features,
        boolean isRecommended
) {
}
