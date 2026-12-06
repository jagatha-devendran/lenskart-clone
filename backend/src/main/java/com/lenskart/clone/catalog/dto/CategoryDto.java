package com.lenskart.clone.catalog.dto;

import com.lenskart.clone.catalog.entity.Category;

public record CategoryDto(Long id, String name, String slug, Long parentId) {
    public static CategoryDto from(Category category) {
        return new CategoryDto(category.getId(), category.getName(), category.getSlug(), category.getParentId());
    }
}
