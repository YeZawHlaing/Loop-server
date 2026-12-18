package com.server.loop.service;

import com.server.loop.dto.requestDto.PostRequestDto;
import com.server.loop.dto.responseDto.PostResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PostService {
    PostResponseDto create(Long userId, PostRequestDto request);
    public PostResponseDto create(Long userId, PostRequestDto request, List<MultipartFile> imageFiles);
    PostResponseDto getById(Long id);
    List<PostResponseDto> getAll();
    PostResponseDto update(Long id, PostRequestDto request);
    void delete(Long id);
}
