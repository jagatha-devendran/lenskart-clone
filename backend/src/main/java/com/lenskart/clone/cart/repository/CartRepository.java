package com.lenskart.clone.cart.repository;

import com.lenskart.clone.cart.entity.Cart;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByUserId(Long userId);

    @EntityGraph(attributePaths = {
            "items",
            "items.product",
            "items.product.brand",
            "items.variant",
            "items.lensPackage"
    })
    @Query("SELECT c FROM Cart c WHERE c.user.id = :userId")
    Optional<Cart> findDetailedByUserId(@Param("userId") Long userId);
}
