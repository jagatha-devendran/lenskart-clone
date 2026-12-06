package com.lenskart.clone.payment.dto;

public record PaymentVerifyResponse(
        Long orderId,
        String orderNumber,
        String paymentStatus,
        String orderStatus,
        String transactionRef
) {
}
