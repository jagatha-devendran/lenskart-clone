package com.lenskart.clone.coupon.dto;

import com.lenskart.clone.coupon.entity.Coupon;
import java.math.BigDecimal;

public record CouponDto(
        String code,
        String description,
        String discountType,
        BigDecimal discountValue,
        BigDecimal minOrderValue,
        BigDecimal maxDiscount
) {
    public static CouponDto from(Coupon coupon) {
        return new CouponDto(
                coupon.getCode(),
                coupon.getDescription(),
                coupon.getDiscountType(),
                coupon.getDiscountValue(),
                coupon.getMinOrderValue(),
                coupon.getMaxDiscount()
        );
    }
}
