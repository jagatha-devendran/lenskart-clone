package com.lenskart.clone.catalog.repository;

import com.lenskart.clone.catalog.entity.LensPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LensPackageRepository extends JpaRepository<LensPackage, String> {

    @Query("""
            SELECT lp FROM LensPackage lp
            WHERE (:frameType IS NULL OR lp.frameType = :frameType OR lp.frameType = 'any')
              AND (:powerType IS NULL OR lp.powerType = :powerType)
            ORDER BY lp.position ASC, lp.price ASC
            """)
    List<LensPackage> findFiltered(
            @Param("frameType") String frameType,
            @Param("powerType") String powerType
    );
}
