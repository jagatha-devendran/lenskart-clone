package com.lenskart.clone.order.controller;

import com.lenskart.clone.order.Service.OrderService;
import com.lenskart.clone.order.dto.OrderPageResponse;
import com.lenskart.clone.order.dto.OrderResponse;
import com.lenskart.clone.order.dto.PlaceOrderRequest;
import com.lenskart.clone.user.service.AuthenticatedUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final AuthenticatedUserService authenticatedUserService;

    public OrderController(OrderService orderService, AuthenticatedUserService authenticatedUserService) {
        this.orderService = orderService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody PlaceOrderRequest request) {
        OrderResponse response = orderService.placeOrder(authenticatedUserService.requireCurrentUser(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<OrderPageResponse> listOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(orderService.listOrders(authenticatedUserService.requireCurrentUserId(), page, size));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrder(authenticatedUserService.requireCurrentUserId(), orderId));
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.cancelOrder(authenticatedUserService.requireCurrentUserId(), orderId));
    }
}
