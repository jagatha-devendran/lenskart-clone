package com.lenskart.clone.catalog.repository;

import com.lenskart.clone.catalog.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    List<ProductVariant> findByProductIdOrderByPositionAscIdAsc(Long productId);

    Optional<ProductVariant> findByIdAndProductId(Long id, Long productId);

    @Query("SELECT v.product.id FROM ProductVariant v WHERE v.product.id IN :productIds AND v.stock > 0")
    List<Long> findInStockProductIds(@Param("productIds") Collection<Long> productIds);

    @Modifying
    @Query("UPDATE ProductVariant v SET v.stock = v.stock - :qty WHERE v.id = :variantId AND v.stock >= :qty")
    int decrementStock(@Param("variantId") Long variantId, @Param("qty") int qty);

    @Modifying
    @Query("UPDATE ProductVariant v SET v.stock = v.stock + :qty WHERE v.id = :variantId")
    int incrementStock(@Param("variantId") Long variantId, @Param("qty") int qty);
}
