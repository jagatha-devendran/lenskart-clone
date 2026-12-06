package com.lenskart.clone.payment.controller;

import com.lenskart.clone.payment.dto.PaymentVerifyRequest;
import com.lenskart.clone.payment.dto.PaymentVerifyResponse;
import com.lenskart.clone.payment.service.PaymentService;
import com.lenskart.clone.user.service.AuthenticatedUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final AuthenticatedUserService authenticatedUserService;

    public PaymentController(PaymentService paymentService, AuthenticatedUserService authenticatedUserService) {
        this.paymentService = paymentService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping("/methods")
    public ResponseEntity<List<String>> listMethods() {
        return ResponseEntity.ok(paymentService.listMethods());
    }

    @PostMapping("/verify")
    public ResponseEntity<PaymentVerifyResponse> verifyPayment(@RequestBody PaymentVerifyRequest request) {
        return ResponseEntity.ok(paymentService.verifyPayment(authenticatedUserService.requireCurrentUserId(), request));
    }
}
