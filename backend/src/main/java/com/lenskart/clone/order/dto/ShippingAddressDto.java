package com.lenskart.clone.order.dto;

import com.lenskart.clone.order.entity.Order;

public record ShippingAddressDto(
        String name,
        String phone,
        String line1,
        String line2,
        String city,
        String state,
        String pincode
) {
    public static ShippingAddressDto from(Order order) {
        return new ShippingAddressDto(
                order.getShipName(),
                order.getShipPhone(),
                order.getShipLine1(),
                order.getShipLine2(),
                order.getShipCity(),
                order.getShipState(),
                order.getShipPincode()
        );
    }
}
