package com.limecoding.slowlog.user.dto;

import com.limecoding.slowlog.user.User;

public record UserDto(
        Long id,
        String email,
        String nickname
) {


    public static UserDto from(User user) {
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getNickname()
        );
    }
}
