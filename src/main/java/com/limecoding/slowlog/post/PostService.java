package com.limecoding.slowlog.post;

import com.limecoding.slowlog.post.dto.CreatePostRequestDto;
import com.limecoding.slowlog.post.dto.PostDto;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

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

    public PostDto getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("요청하신 게시글을 찾을 수 없습니다."));

        return PostDto.from(post);
    }
}
