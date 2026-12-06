package com.server.loop.service;


import com.server.loop.dto.requestDto.ClosetItemsRequestDto;
import com.server.loop.dto.responseDto.ClosetItemsResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ClosetItemsService {

    ClosetItemsResponseDto createClosetItem(ClosetItemsRequestDto requestDto, MultipartFile imageFile);

    ClosetItemsResponseDto getClosetItemById(Long id);

    List<ClosetItemsResponseDto> getAllClosetItems();

    List<ClosetItemsResponseDto> getClosetItemsByUserId(Long userId);

    ClosetItemsResponseDto updateClosetItem(Long id, ClosetItemsRequestDto requestDto, MultipartFile imageFile);

    void deleteClosetItem(Long id);
}