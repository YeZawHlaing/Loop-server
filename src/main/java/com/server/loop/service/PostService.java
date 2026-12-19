package com.server.loop.service;

import com.server.loop.dto.requestDto.PostRequestDto;
import com.server.loop.dto.responseDto.PostResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.data.domain.Pageable;
import java.util.List;

public interface PostService {
    PostResponseDto create(Long userId, PostRequestDto request);
    public PostResponseDto create(Long userId, PostRequestDto request, List<MultipartFile> imageFiles);
    PostResponseDto getById(Long id);
    List<PostResponseDto> getAll();
    PostResponseDto update(Long id, PostRequestDto request);
    void delete(Long id);

    Page<PostResponseDto> getExplorePosts(Long userId, Pageable pageable);

    Page<PostResponseDto> getRelatedPosts(Long postId, Long userId, Long hashtagId, Pageable pageable);
}
