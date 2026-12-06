package com.lenskart.clone.cart.dto;

import java.math.BigDecimal;

public record CartItemDto(
        Long id,
        Long productId,
        Long variantId,
        String title,
        String brandName,
        String imageUrl,
        String colour,
        String sizeLabel,
        String lensPackageId,
        String lensPackageName,
        String powerType,
        int quantity,
        BigDecimal unitMrp,
        BigDecimal unitPrice,
        BigDecimal lensPrice,
        BigDecimal lineTotal
) {
}
