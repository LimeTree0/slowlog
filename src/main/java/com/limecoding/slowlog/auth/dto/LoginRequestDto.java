package com.limecoding.slowlog.auth.dto;

public record LoginRequestDto(
        String email,
        String password
) {
}
