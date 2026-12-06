package com.lenskart.clone.order.dto;

public record PlaceOrderRequest(Long addressId, String paymentMethod) {
}
