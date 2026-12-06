package com.lenskart.clone.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        Long cartId,
        List<CartItemDto> items,
        String couponCode,
        BigDecimal mrpTotal,
        BigDecimal subtotal,
        BigDecimal couponDiscount,
        BigDecimal deliveryFee,
        BigDecimal payableAmount,
        int itemCount
) {
}
