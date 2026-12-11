package com.server.loop.service;

import com.server.loop.dto.requestDto.PostRequestDto;
import com.server.loop.dto.responseDto.PostResponseDto;

import java.util.List;

public interface PostService {

    PostResponseDto createPost(
            PostRequestDto dto
    );

    PostResponseDto getPostById(Long postId);

    List<PostResponseDto> getAllPosts();

    List<PostResponseDto> getPostsByUserId(Long userId);

    List<PostResponseDto> getPostsByHashtagId(Long hashtagId);

    PostResponseDto updatePost(Long postId, PostRequestDto dto);

    void deletePost(Long postId);


}
