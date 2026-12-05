package com.limecoding.slowlog.user.dto;

public record JoinUserRequestDto(
        String email,
        String password,
        String nickname
) {

    @Override
    public String toString() {
        return "email: %s, password: *******, nickname: %s".formatted(email, nickname);
    }
}
