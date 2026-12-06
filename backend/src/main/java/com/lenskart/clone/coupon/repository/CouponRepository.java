package com.lenskart.clone.coupon.repository;

import com.lenskart.clone.coupon.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
    List<Coupon> findByActiveTrueOrderByIdAsc();

    Optional<Coupon> findByCodeIgnoreCase(String code);
}
