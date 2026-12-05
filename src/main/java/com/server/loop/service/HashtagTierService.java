package com.server.loop.service;

import com.server.loop.dto.requestDto.HashtagTierRequestDto;
import com.server.loop.dto.responseDto.HashtagTierResponseDto;
import java.util.List;

public interface HashtagTierService {

    HashtagTierResponseDto create(HashtagTierRequestDto requestDto);

    List<HashtagTierResponseDto> getAll();

    HashtagTierResponseDto getById(Long id);

    HashtagTierResponseDto update(Long id, HashtagTierRequestDto requestDto);

    void delete(Long id);
}