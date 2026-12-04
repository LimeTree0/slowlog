package com.limecoding.slowlog.post;

import com.limecoding.slowlog.post.dto.CreatePostRequestDto;
import com.limecoding.slowlog.post.dto.PostDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;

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
    ) throws URISyntaxException {

        Long id = postService.createPost(request);

        return ResponseEntity.created(new URI("/api/posts/" + id)).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDto> getPostById(
            @PathVariable("id") Long id
    ) {
        PostDto post = postService.getPostById(id);

        return ResponseEntity.ok(post);
    }
}
