package com.limecoding.slowlog.post;

import com.limecoding.slowlog.post.dto.CreatePostRequestDto;
import com.limecoding.slowlog.post.dto.PostDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<Long> createPost(
            @RequestBody CreatePostRequestDto request
    ) {

        Long id = postService.createPost(request);

        return ResponseEntity.ok(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDto> getPostById(
            @PathVariable("id") Long id
    ) {
        PostDto post = postService.getPostById(id);

        return ResponseEntity.ok(post);
    }
}
