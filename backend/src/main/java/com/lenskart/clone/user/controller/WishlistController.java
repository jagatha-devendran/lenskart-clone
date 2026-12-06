package com.lenskart.clone.user.controller;

import com.lenskart.clone.user.dto.WishlistResponse;
import com.lenskart.clone.user.service.AuthenticatedUserService;
import com.lenskart.clone.user.service.WishlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;
    private final AuthenticatedUserService authenticatedUserService;

    public WishlistController(WishlistService wishlistService, AuthenticatedUserService authenticatedUserService) {
        this.wishlistService = wishlistService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping
    public ResponseEntity<WishlistResponse> getWishlist() {
        return ResponseEntity.ok(wishlistService.getWishlist(authenticatedUserService.requireCurrentUserId()));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<WishlistResponse> add(@PathVariable Long productId) {
        return ResponseEntity.ok(wishlistService.add(authenticatedUserService.requireCurrentUser(), productId));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<WishlistResponse> remove(@PathVariable Long productId) {
        return ResponseEntity.ok(wishlistService.remove(authenticatedUserService.requireCurrentUserId(), productId));
    }
}
