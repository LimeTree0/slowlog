package com.limecoding.slowlog.exception;

public class PostNotFoundException extends BusinessException {
    public PostNotFoundException(String message) {
        super(message);
    }
}
