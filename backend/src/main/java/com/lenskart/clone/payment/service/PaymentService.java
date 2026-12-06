package com.lenskart.clone.payment.service;

import com.lenskart.clone.order.entity.Order;
import com.lenskart.clone.order.entity.Payment;
import com.lenskart.clone.order.repository.OrderRepository;
import com.lenskart.clone.order.repository.PaymentRepository;
import com.lenskart.clone.payment.dto.PaymentVerifyRequest;
import com.lenskart.clone.payment.dto.PaymentVerifyResponse;
import com.lenskart.clone.user.config.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public PaymentService(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    public List<String> listMethods() {
        return List.of("COD", "FAKE_PREPAID");
    }

    @Transactional
    public PaymentVerifyResponse verifyPayment(Long userId, PaymentVerifyRequest request) {
        if (request == null || request.orderId() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "orderId is required");
        }

        Order order = orderRepository.findByIdAndUserId(request.orderId(), userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));

        if (!"FAKE_PREPAID".equalsIgnoreCase(order.getPaymentMethod())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Payment verification is only applicable to FAKE_PREPAID orders");
        }
        if ("CANCELLED".equalsIgnoreCase(order.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "Cannot verify payment for a cancelled order");
        }

        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payment record not found"));

        boolean success = Boolean.TRUE.equals(request.success());
        if (success) {
            String ref = "FAKE-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
            payment.setStatus("PAID");
            payment.setTransactionRef(ref);
            order.setPaymentStatus("PAID");
            order.setStatus("CONFIRMED");
        } else {
            payment.setStatus("FAILED");
            order.setPaymentStatus("FAILED");
        }

        paymentRepository.save(payment);
        orderRepository.save(order);

        return new PaymentVerifyResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getPaymentStatus(),
                order.getStatus(),
                payment.getTransactionRef()
        );
    }
}
