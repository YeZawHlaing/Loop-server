package com.server.loop.service;

import java.util.List;

import com.server.loop.dto.requestDto.ClosetItemsRequestDto;
import com.server.loop.dto.responseDto.ClosetItemsResponseDto;

public interface ClosetItemsService {

    ClosetItemsResponseDto createClosetItem(ClosetItemsRequestDto requestDto);

    ClosetItemsResponseDto getClosetItemById(Long id);

    List<ClosetItemsResponseDto> getAllClosetItems();

    List<ClosetItemsResponseDto> getClosetItemsByUserId(Long userId);

    ClosetItemsResponseDto updateClosetItem(Long id, ClosetItemsRequestDto requestDto);

    void deleteClosetItem(Long id);

}