package com.lenskart.clone.user.dto;

import com.lenskart.clone.user.entity.Address;

public record AddressDto(
        Long id,
        String label,
        String name,
        String phone,
        String line1,
        String line2,
        String city,
        String state,
        String pincode,
        boolean isDefault
) {
    public static AddressDto from(Address address) {
        return new AddressDto(
                address.getId(),
                address.getLabel(),
                address.getName(),
                address.getPhone(),
                address.getLine1(),
                address.getLine2(),
                address.getCity(),
                address.getState(),
                address.getPincode(),
                Boolean.TRUE.equals(address.getIsDefault())
        );
    }
}
