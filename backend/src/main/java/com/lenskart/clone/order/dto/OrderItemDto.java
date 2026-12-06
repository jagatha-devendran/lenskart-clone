package com.lenskart.clone.order.dto;

import com.lenskart.clone.order.entity.OrderItem;
import java.math.BigDecimal;

public record OrderItemDto(
        Long id,
        Long productId,
        Long variantId,
        String title,
        String brandName,
        String imageUrl,
        String lensPackageName,
        String powerType,
        int quantity,
        BigDecimal unitMrp,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
    public static OrderItemDto from(OrderItem item) {
        return new OrderItemDto(
                item.getId(),
                item.getProductId(),
                item.getVariantId(),
                item.getTitle(),
                item.getBrandName(),
                item.getImageUrl(),
                item.getLensPackageName(),
                item.getPowerType(),
                item.getQuantity(),
                item.getUnitMrp(),
                item.getUnitPrice(),
                item.getLineTotal()
        );
    }
}
