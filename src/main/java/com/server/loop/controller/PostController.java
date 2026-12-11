package com.server.loop.controller;

import com.server.loop.dto.requestDto.PostRequestDto;
import com.server.loop.dto.responseDto.PostResponseDto;
import com.server.loop.service.PostService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/posts")
@AllArgsConstructor
public class PostController {

    private final PostService postService;

    // Create post
    @PostMapping
    public ResponseEntity<PostResponseDto> createPost(
            @Valid @RequestPart("post") PostRequestDto postRequestDto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                postService.createPost(postRequestDto)
        );
    }

    // Get post by ID
    @GetMapping("/{postId}")
    public ResponseEntity<PostResponseDto> getPostById(
            @PathVariable Long postId
    ) {
        return ResponseEntity.ok(
                postService.getPostById(postId)
        );
    }

    // Get all posts
    @GetMapping
    public ResponseEntity<List<PostResponseDto>> getAllPosts() {
        return ResponseEntity.ok(
                postService.getAllPosts()
        );
    }

    // Get posts by user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PostResponseDto>> getPostsByUserId(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                postService.getPostsByUserId(userId)
        );
    }

    // Get posts by hashtag ID
    @GetMapping("/hashtag/{hashtagId}")
    public ResponseEntity<List<PostResponseDto>> getPostsByHashtagId(
            @PathVariable Long hashtagId
    ) {
        return ResponseEntity.ok(
                postService.getPostsByHashtagId(hashtagId)
        );
    }

    // Update post
    @PutMapping("/{postId}")
    public ResponseEntity<PostResponseDto> updatePost(
            @PathVariable Long postId,
            @Valid @RequestPart("post") PostRequestDto postRequestDto
    ) {
        return ResponseEntity.ok(
                postService.updatePost(postId, postRequestDto)
        );
    }

    // Delete post
    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Long postId
    ) {
        postService.deletePost(postId);
        return ResponseEntity.noContent().build();
    }
}