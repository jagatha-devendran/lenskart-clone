package com.lenskart.clone.coupon.controller;

import com.lenskart.clone.cart.Service.CartService;
import com.lenskart.clone.cart.dto.CartResponse;
import com.lenskart.clone.coupon.dto.ApplyCouponRequest;
import com.lenskart.clone.coupon.dto.CouponDto;
import com.lenskart.clone.coupon.service.CouponService;
import com.lenskart.clone.user.service.AuthenticatedUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CouponController {

    private final CouponService couponService;
    private final CartService cartService;
    private final AuthenticatedUserService authenticatedUserService;

    public CouponController(
            CouponService couponService,
            CartService cartService,
            AuthenticatedUserService authenticatedUserService
    ) {
        this.couponService = couponService;
        this.cartService = cartService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping("/coupons")
    public ResponseEntity<List<CouponDto>> listActiveCoupons() {
        return ResponseEntity.ok(couponService.listActiveCoupons());
    }

    @PostMapping("/cart/coupon")
    public ResponseEntity<CartResponse> applyCoupon(@RequestBody ApplyCouponRequest request) {
        String code = request == null ? null : request.code();
        return ResponseEntity.ok(cartService.applyCoupon(authenticatedUserService.requireCurrentUser(), code));
    }

    @DeleteMapping("/cart/coupon")
    public ResponseEntity<CartResponse> removeCoupon() {
        return ResponseEntity.ok(cartService.removeCoupon(authenticatedUserService.requireCurrentUser()));
    }
}
