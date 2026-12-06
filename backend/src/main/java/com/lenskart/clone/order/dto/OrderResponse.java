package com.lenskart.clone.order.dto;

import com.lenskart.clone.order.entity.Order;
import com.lenskart.clone.order.entity.OrderItem;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        String status,
        String paymentMethod,
        String paymentStatus,
        BigDecimal mrpTotal,
        BigDecimal subtotal,
        String couponCode,
        BigDecimal couponDiscount,
        BigDecimal deliveryFee,
        BigDecimal payableAmount,
        ShippingAddressDto shippingAddress,
        List<OrderItemDto> items,
        Instant placedAt
) {
    public static OrderResponse from(Order order, List<OrderItem> items) {
        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getPaymentMethod(),
                order.getPaymentStatus(),
                order.getMrpTotal(),
                order.getSubtotal(),
                order.getCouponCode(),
                order.getCouponDiscount(),
                order.getDeliveryFee(),
                order.getPayableAmount(),
                ShippingAddressDto.from(order),
                items.stream().map(OrderItemDto::from).toList(),
                order.getPlacedAt()
        );
    }
}
