package com.limecoding.slowlog.user;

import com.limecoding.slowlog.exception.BusinessException;
import com.limecoding.slowlog.exception.ErrorCode;
import org.springframework.security.crypto.password.PasswordEncoder;

public record RawPassword(String value) {
    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 64;

    public RawPassword {
        if (value == null || value.isBlank()) {
            throw new BusinessException(
                    ErrorCode.INVALID_USER_PASSWORD,
                    "비밀번호는 비어있을 수 없습니다.");
        }

        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new BusinessException(
                    ErrorCode.INVALID_USER_PASSWORD,
                    "비밀번호는 %d자 이상 %d자 이하여야 합니다.".formatted(MIN_LENGTH, MAX_LENGTH));
        }
    }

    public EncodedPassword encode(PasswordEncoder encoder) {
        return new EncodedPassword(encoder.encode(value));
    }

    @Override
    public String toString() {
        return "RawPassword[******]";
    }
}
