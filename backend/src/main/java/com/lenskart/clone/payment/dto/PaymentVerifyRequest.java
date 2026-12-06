package com.lenskart.clone.payment.dto;

public record PaymentVerifyRequest(Long orderId, Boolean success) {
}
