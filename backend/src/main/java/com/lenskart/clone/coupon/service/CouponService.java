package com.lenskart.clone.coupon.service;

import com.lenskart.clone.coupon.dto.CouponDto;
import com.lenskart.clone.coupon.entity.Coupon;
import com.lenskart.clone.coupon.repository.CouponRepository;
import com.lenskart.clone.user.config.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;

@Service
public class CouponService {

    private static final HttpStatus UNPROCESSABLE = HttpStatus.valueOf(422);

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Transactional(readOnly = true)
    public List<CouponDto> listActiveCoupons() {
        Instant now = Instant.now();
        return couponRepository.findByActiveTrueOrderByIdAsc()
                .stream()
                .filter(c -> c.getExpiresAt() == null || c.getExpiresAt().isAfter(now))
                .map(CouponDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CouponValidationResult validateAndCompute(String rawCode, BigDecimal subtotal) {
        if (rawCode == null || rawCode.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Coupon code is required");
        }
        String code = rawCode.trim().toUpperCase();
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new ApiException(UNPROCESSABLE, "Invalid coupon code"));

        if (!Boolean.TRUE.equals(coupon.getActive())) {
            throw new ApiException(UNPROCESSABLE, "Coupon is not active");
        }
        if (coupon.getExpiresAt() != null && !coupon.getExpiresAt().isAfter(Instant.now())) {
            throw new ApiException(UNPROCESSABLE, "Coupon has expired");
        }
        if (subtotal.compareTo(coupon.getMinOrderValue()) < 0) {
            throw new ApiException(
                    UNPROCESSABLE,
                    "Minimum order value of Rs. " + coupon.getMinOrderValue() + " required for coupon " + coupon.getCode()
            );
        }

        BigDecimal discount;
        if ("PERCENT".equalsIgnoreCase(coupon.getDiscountType())) {
            discount = subtotal
                    .multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            if (coupon.getMaxDiscount() != null && discount.compareTo(coupon.getMaxDiscount()) > 0) {
                discount = coupon.getMaxDiscount();
            }
        } else {
            discount = coupon.getDiscountValue();
        }
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }
        return new CouponValidationResult(coupon.getCode(), discount.setScale(2, RoundingMode.HALF_UP));
    }

    public record CouponValidationResult(String code, BigDecimal discount) {
    }
}
