package com.server.loop.service;

import com.server.loop.dto.requestDto.PageRequestDto;
import com.server.loop.dto.responseDto.PageResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PageService {
    public PageResponseDto create(Long ownerId, PageRequestDto request, MultipartFile pageImageFile);
    public PageResponseDto create(Long ownerId, PageRequestDto request);
    PageResponseDto getById(Long id);
    List<PageResponseDto> getAll();
    List<PageResponseDto> getShopsByPostHashtags(Long postId);
    PageResponseDto update(Long id, PageRequestDto request);
    void delete(Long id);
}
