package com.limecoding.slowlog.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.net.URI;

/**
 * 에러 응답에 쓰이는 코드. 상수 이름이 그대로 ProblemDetail의 code 확장 필드가 되고,
 * type URI도 이름에서 파생된다(POST_NOT_FOUND -> .../post-not-found).
 */
@Getter
public enum ErrorCode {

    // POST ERROR
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없음"),

    INVALID_POST_TITLE(HttpStatus.BAD_REQUEST, "잘못된 게시글 제목"),
    INVALID_POST_CONTENT(HttpStatus.BAD_REQUEST, "잘못된 게시글 내용"),

    // USER ERROR
    INVALID_USER_EMAIL(HttpStatus.BAD_REQUEST, "잘못된 이메일"),
    INVALID_USER_PASSWORD(HttpStatus.BAD_REQUEST, "잘못된 비밀번호"),
    INVALID_USER_NICKNAME(HttpStatus.BAD_REQUEST, "잘못된 닉네임"),
    USER_EMAIL_EXISTS(HttpStatus.CONFLICT, "이미 존재하는 이메일"),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 사용자"),
    USER_LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "로그인 실패"),
    USER_LOGIN_REQUIRED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");


    private static final String TYPE_BASE_URI = "https://slowlog.dev/errors/";

    private final HttpStatus status;
    private final String title;
    private final URI type;

    ErrorCode(HttpStatus status, String title) {
        this.status = status;
        this.title = title;
        this.type = URI.create(TYPE_BASE_URI + name().toLowerCase().replace('_', '-'));
    }

    public String getCode() {
        return name();
    }
}
