package com.limecoding.slowlog.user;

import com.limecoding.slowlog.exception.BusinessException;
import com.limecoding.slowlog.exception.ErrorCode;
import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Table(name = "users")
@Entity
public class User {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;

    @Column(unique = true)
    private String email;
    private String password;
    private String nickname;


    protected User() {

    }

    private User(String email, String password, String nickname) {
        validateEmail(email);
        this.email = email;

        validatePassword(password);
        this.password = password;

        validateNickname(nickname);
        this.nickname = nickname;
    }

    public static User join(
            String email,
            String password,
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

    private void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new BusinessException(
                    ErrorCode.INVALID_USER_PASSWORD,
                    "비밀번호는 비어있을 수 없습니다.");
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
