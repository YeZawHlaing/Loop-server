package com.server.loop.service;

import com.server.loop.dto.requestDto.HashtagRequestDto;
import com.server.loop.dto.responseDto.HashtagResponseDto;

import java.util.List;

public interface HashtagService {
    HashtagResponseDto create(HashtagRequestDto request);
    HashtagResponseDto getById(Long id);
    List<HashtagResponseDto> getAll();
    List<HashtagResponseDto> getByTierId(Long tierId);
    HashtagResponseDto update(Long id, HashtagRequestDto request);
    void delete(Long id);
}