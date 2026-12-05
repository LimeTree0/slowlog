package com.limecoding.slowlog.user;

import com.limecoding.slowlog.exception.BusinessException;
import com.limecoding.slowlog.exception.ErrorCode;
import jakarta.persistence.*;
import lombok.Getter;

import java.util.Objects;

@Getter
@Table(name = "users",
uniqueConstraints = @UniqueConstraint(name="uk_users_email", columnNames = "email"))
@Entity
public class User {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String nickname;

    @Embedded
    private EncodedPassword password;

    protected User() {

    }

    private User(String email, EncodedPassword password, String nickname) {
        validateEmail(email);
        this.email = email;

        this.password = Objects.requireNonNull(password);

        validateNickname(nickname);
        this.nickname = nickname;
    }

    public static User join(
            String email,
            EncodedPassword password,
            String nickname
    ) {
        return new User(email, password, nickname);
    }

    private void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new BusinessException(
                    ErrorCode.INVALID_USER_EMAIL,
                    "이메일은 비어있을 수 없습니다.");
        }
    }

    private void validateNickname(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new BusinessException(
                    ErrorCode.INVALID_USER_NICKNAME,
                    "닉네임은 비어있을 수 없습니다.");
        }
    }
}
