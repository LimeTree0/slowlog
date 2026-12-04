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

    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없음"),

    INVALID_POST_TITLE(HttpStatus.BAD_REQUEST, "잘못된 게시글 제목"),
    INVALID_POST_CONTENT(HttpStatus.BAD_REQUEST, "잘못된 게시글 내용");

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
