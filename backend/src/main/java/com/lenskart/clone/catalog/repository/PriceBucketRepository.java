package com.lenskart.clone.catalog.repository;

import com.lenskart.clone.catalog.entity.PriceBucket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PriceBucketRepository extends JpaRepository<PriceBucket, String> {
    List<PriceBucket> findAllByOrderByPositionAsc();
}
