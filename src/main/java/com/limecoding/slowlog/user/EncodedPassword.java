package com.limecoding.slowlog.user;

import com.limecoding.slowlog.exception.BusinessException;
import com.limecoding.slowlog.exception.ErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.springframework.security.crypto.password.PasswordEncoder;

@Embeddable
public class EncodedPassword {

    @Column(name = "password", nullable = false)
    private String value;

    protected EncodedPassword() {

    }

    EncodedPassword(String value) {
        this.value = value;
    }

    public boolean matches(String rawPassword, PasswordEncoder encoder) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new BusinessException(ErrorCode.USER_LOGIN_FAILED);
        }

        return encoder.matches(rawPassword, value);
    }

    @Override
    public String toString() {
        return "EncodedPassword[******]";
    }
}
