package com.limecoding.slowlog.post;

import com.limecoding.slowlog.exception.BusinessException;
import com.limecoding.slowlog.exception.ErrorCode;
import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
public class Post {

    private static final int MAX_TITLE_LENGTH = 255;

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;

    @Column(nullable = false, length = MAX_TITLE_LENGTH)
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

        validateTitle(title);
        validateContent(content);

        return new Post(title, content);
    }

    public void updateTitle(String title) {
        validateTitle(title);

        this.title = title;
    }

    public void updateContent(String content) {
        validateContent(content);

        this.content = content;
    }


    private static void validateContent(String content) {
        if (content == null || content.isBlank()) {
            throw new BusinessException(
                    ErrorCode.INVALID_POST_CONTENT, "내용은 비어있을 수 없습니다.");
        }
    }

    private static void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new BusinessException(
                    ErrorCode.INVALID_POST_TITLE, "제목은 비어있을 수 없습니다.");
        }

        if (title.length() > MAX_TITLE_LENGTH) {
            throw new BusinessException(
                    ErrorCode.INVALID_POST_TITLE,
                    "제목의 길이는 %d자를 넘을 수 없습니다.".formatted(MAX_TITLE_LENGTH));
        }
    }
}
