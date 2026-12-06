package com.lenskart.clone.catalog.repository;

import com.lenskart.clone.catalog.entity.FilterOption;
import com.lenskart.clone.catalog.entity.FilterOptionId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FilterOptionRepository extends JpaRepository<FilterOption, FilterOptionId> {
    List<FilterOption> findByCategoryIdOrderByFilterIdAscPositionAsc(Long categoryId);

    List<FilterOption> findAllByOrderByFilterIdAscPositionAsc();
}
