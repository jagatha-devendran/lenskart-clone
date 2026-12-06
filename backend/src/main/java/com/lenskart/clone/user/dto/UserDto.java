package com.lenskart.clone.user.dto;

import com.lenskart.clone.user.entity.User;

public record UserDto(Long id, String name, String email, String phone) {
    public static UserDto from(User user) {
        return new UserDto(user.getId(), user.getName(), user.getEmail(), user.getPhone());
    }
}
