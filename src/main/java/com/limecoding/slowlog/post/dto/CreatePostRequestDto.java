package com.limecoding.slowlog.post.dto;

public record CreatePostRequestDto(
        String title,
        String content
) {
}
