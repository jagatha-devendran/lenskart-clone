package com.lenskart.clone.catalog.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "filter_options")
@IdClass(FilterOptionId.class)
public class FilterOption {

    @Id
    @Column(name = "filter_id", length = 60)
    private String filterId;

    @Id
    @Column(name = "option_id", length = 60)
    private String optionId;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(name = "match_value", nullable = false, length = 120)
    private String matchValue;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "filter_type", nullable = false, length = 40)
    private String filterType = "TYPE_FILTER_CHECKMARK";

    @Column(name = "image_url", length = 700)
    private String imageUrl;

    @Column(nullable = false)
    private Short position = 0;

    public String getFilterId() {
        return filterId;
    }

    public void setFilterId(String filterId) {
        this.filterId = filterId;
    }

    public String getOptionId() {
        return optionId;
    }

    public void setOptionId(String optionId) {
        this.optionId = optionId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMatchValue() {
        return matchValue;
    }

    public void setMatchValue(String matchValue) {
        this.matchValue = matchValue;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getFilterType() {
        return filterType;
    }

    public void setFilterType(String filterType) {
        this.filterType = filterType;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Short getPosition() {
        return position;
    }

    public void setPosition(Short position) {
        this.position = position;
    }
}
