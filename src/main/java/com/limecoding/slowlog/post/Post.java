package com.limecoding.slowlog.post;

import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
public class Post {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    protected Post() {
    }

    private Post(String title, String content) {
        this.title = title;
        this.content = content;
    }


    public static Post createPost(
            String title,
            String content
    ) {
        return new Post(title, content);
    }
}
