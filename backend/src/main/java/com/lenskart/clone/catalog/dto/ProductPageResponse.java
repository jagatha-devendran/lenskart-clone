package com.lenskart.clone.catalog.dto;

import java.util.List;

public record ProductPageResponse(
        List<ProductSummaryDto> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
