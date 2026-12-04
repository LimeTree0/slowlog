package com.limecoding.slowlog.post.dto;

import com.limecoding.slowlog.post.Post;

public record PostDto(
        Long id,
        String title,
        String content
) {

    public static PostDto from(Post post) {
        return new PostDto(
                post.getId(),
                post.getTitle(),
                post.getContent());
    }
}
