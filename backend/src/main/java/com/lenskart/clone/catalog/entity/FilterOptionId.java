package com.lenskart.clone.catalog.entity;

import java.io.Serializable;
import java.util.Objects;

public class FilterOptionId implements Serializable {

    private String filterId;
    private String optionId;

    public FilterOptionId() {
    }

    public FilterOptionId(String filterId, String optionId) {
        this.filterId = filterId;
        this.optionId = optionId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FilterOptionId that)) return false;
        return Objects.equals(filterId, that.filterId) && Objects.equals(optionId, that.optionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(filterId, optionId);
    }
}
