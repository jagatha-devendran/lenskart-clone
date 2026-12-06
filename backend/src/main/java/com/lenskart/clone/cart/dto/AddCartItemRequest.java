package com.lenskart.clone.cart.dto;

public record AddCartItemRequest(
        Long productId,
        Long variantId,
        String lensPackageId,
        Integer quantity
) {
}
