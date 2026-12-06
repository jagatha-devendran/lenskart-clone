package com.lenskart.clone.user.dto;

public record AddressRequest(
        String label,
        String name,
        String phone,
        String line1,
        String line2,
        String city,
        String state,
        String pincode,
        Boolean isDefault
) {
}
