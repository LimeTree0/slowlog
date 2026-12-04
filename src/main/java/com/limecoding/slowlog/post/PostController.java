package com.limecoding.slowlog.post;

import com.limecoding.slowlog.post.dto.CreatePostRequestDto;
import com.limecoding.slowlog.post.dto.EditPostRequestDto;
import com.limecoding.slowlog.post.dto.PostDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<Void> createPost(
            @RequestBody CreatePostRequestDto request
    ) {

        Long id = postService.createPost(request);

        // location 주소
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();

        return ResponseEntity.created(location).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDto> getPostById(
            @PathVariable("id") Long id
    ) {
        PostDto post = postService.getPostById(id);

        return ResponseEntity.ok(post);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> editPost(
            @PathVariable("id") Long id,
            @RequestBody EditPostRequestDto requestDto
    ) {
        postService.editPost(id, requestDto);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable("id") Long id
    ) {
        postService.deletePost(id);

        return ResponseEntity.noContent().build();
    }
}
