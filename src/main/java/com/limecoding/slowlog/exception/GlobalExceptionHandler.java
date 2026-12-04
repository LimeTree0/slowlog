package com.limecoding.slowlog.exception;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String TYPE_BASE_URI = "https://slowlog.dev/errors/";

    /**
     * 모든 비즈니스 예외의 단일 처리 지점. 상태코드와 title은 예외가 들고 온 ErrorCode에서
     * 가져오므로, 에러를 추가할 때 핸들러를 늘리지 않고 ErrorCode만 추가하면 된다.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetail> handleBusinessException(BusinessException ex) {
        ErrorCode errorCode = ex.getErrorCode();

        ProblemDetail pd = problemDetail(
                errorCode.getStatus(),
                errorCode.getTitle(),
                ex.getMessage(),
                errorCode.getCode());

        return ResponseEntity.of(pd).build();
    }

    /**
     * 예상하지 못한 예외. 내부 메시지는 응답에 담지 않고 로그로만 남긴다.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpectedException(Exception ex) {
        log.error("Unhandled exception", ex);

        ProblemDetail pd = problemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "서버 내부 오류",
                "서버 내부에 오류가 발생하였습니다. 관리자에게 문의하세요.",
                "INTERNAL_SERVER_ERROR");

        return ResponseEntity.of(pd).build();
    }

    /**
     * ResponseEntityExceptionHandler가 처리하는 스프링 MVC 예외(잘못된 JSON, 타입 불일치,
     * 지원하지 않는 메서드 등)의 응답에도 code/timestamp/type을 똑같이 얹어서
     * 모든 에러 응답의 모양을 통일한다.
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            @NonNull Exception ex,
            @Nullable Object body,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode statusCode,
            @NonNull WebRequest request
    ) {

        if (body instanceof ProblemDetail pd) {
            HttpStatus status = HttpStatus.resolve(statusCode.value());
            String code = (status != null) ? status.name() : "HTTP_" + statusCode.value();

            decorate(pd, code);
        }

        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }

    private ProblemDetail problemDetail(
            HttpStatus status,
            String title,
            String detail,
            String code
    ) {

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);

        return decorate(pd, code);
    }

    /**
     * code를 기준으로 type URI를 만들고(POST_NOT_FOUND -> .../post-not-found)
     * 확장 필드를 채운다. 코드와 URI가 따로 관리되면서 어긋나는 것을 막는다.
     */
    private ProblemDetail decorate(ProblemDetail pd, String code) {
        pd.setType(URI.create(TYPE_BASE_URI + code.toLowerCase().replace('_', '-')));
        pd.setProperty("code", code);
        pd.setProperty("timestamp", Instant.now());

        return pd;
    }
}
