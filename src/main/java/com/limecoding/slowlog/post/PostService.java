package com.limecoding.slowlog.post;

import com.limecoding.slowlog.exception.BusinessException;
import com.limecoding.slowlog.exception.ErrorCode;
import com.limecoding.slowlog.post.dto.CreatePostRequestDto;
import com.limecoding.slowlog.post.dto.EditPostRequestDto;
import com.limecoding.slowlog.post.dto.PostDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Service
public class PostService {

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public Long createPost(CreatePostRequestDto request) {
        Post post = Post.createPost(request.title(), request.content());

        Post save = postRepository.save(post);

        return save.getId();
    }

    @Transactional(readOnly = true)
    public PostDto getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.POST_NOT_FOUND, "요청하신 게시글을 찾을 수 없습니다."));

        return PostDto.from(post);
    }


    public void editPost(Long id, EditPostRequestDto requestDto) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.POST_NOT_FOUND, "요청하신 게시글을 찾을 수 없습니다."));

        if (requestDto.title() != null) {
            post.updateTitle(requestDto.title());
        }

        if (requestDto.content() != null) {
            post.updateContent(requestDto.content());
        }
    }
}
