package com.lenskart.clone.cart.controller;

import com.lenskart.clone.cart.Service.CartService;
import com.lenskart.clone.cart.dto.AddCartItemRequest;
import com.lenskart.clone.cart.dto.CartResponse;
import com.lenskart.clone.cart.dto.UpdateCartItemRequest;
import com.lenskart.clone.user.service.AuthenticatedUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final AuthenticatedUserService authenticatedUserService;

    public CartController(CartService cartService, AuthenticatedUserService authenticatedUserService) {
        this.cartService = cartService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping
    public ResponseEntity<CartResponse> getCart() {
        return ResponseEntity.ok(cartService.getCart(authenticatedUserService.requireCurrentUser()));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(@RequestBody AddCartItemRequest request) {
        return ResponseEntity.ok(cartService.addItem(authenticatedUserService.requireCurrentUser(), request));
    }

    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<CartResponse> updateItem(
            @PathVariable Long cartItemId,
            @RequestBody UpdateCartItemRequest request
    ) {
        return ResponseEntity.ok(cartService.updateItem(authenticatedUserService.requireCurrentUser(), cartItemId, request));
    }

    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<CartResponse> removeItem(@PathVariable Long cartItemId) {
        return ResponseEntity.ok(cartService.removeItem(authenticatedUserService.requireCurrentUser(), cartItemId));
    }

    @DeleteMapping
    public ResponseEntity<CartResponse> clearCart() {
        return ResponseEntity.ok(cartService.clearCart(authenticatedUserService.requireCurrentUser()));
    }
}
