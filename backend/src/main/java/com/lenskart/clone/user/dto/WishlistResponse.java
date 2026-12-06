package com.lenskart.clone.user.dto;

import com.lenskart.clone.catalog.dto.ProductSummaryDto;
import java.util.List;

public record WishlistResponse(int count, List<ProductSummaryDto> items) {
}
