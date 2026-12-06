package com.lenskart.clone.cart.repository;

import com.lenskart.clone.cart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByIdAndCartUserId(Long id, Long userId);

    Optional<CartItem> findByCartIdAndProductIdAndVariantIdAndLensPackageId(
            Long cartId,
            Long productId,
            Long variantId,
            String lensPackageId
    );

    @Query("""
            SELECT ci FROM CartItem ci
            WHERE ci.cart.id = :cartId
              AND ci.product.id = :productId
              AND ci.variant.id = :variantId
              AND ci.lensPackage IS NULL
            """)
    Optional<CartItem> findExistingWithoutPackage(
            @Param("cartId") Long cartId,
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );
}
