package com.server.loop.service;

import com.server.loop.dto.requestDto.HashtagTierRequestDto;
import com.server.loop.dto.responseDto.HashtagTierResponseDto;

import java.util.List;

public interface HashtagTierService {
    HashtagTierResponseDto create(HashtagTierRequestDto request);
    HashtagTierResponseDto getById(Long id);
    List<HashtagTierResponseDto> getAll();
    HashtagTierResponseDto update(Long id, HashtagTierRequestDto request);
    void delete(Long id);
}