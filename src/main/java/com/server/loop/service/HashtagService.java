package com.server.loop.service;

import com.server.loop.dto.requestDto.HashtagPatchRequestDto;
import com.server.loop.dto.requestDto.HashtagRequestDto;
import com.server.loop.dto.responseDto.HashtagResponseDto;
import java.util.List;


public interface HashtagService {

    HashtagResponseDto create(HashtagRequestDto requestDto);

    List<HashtagResponseDto> bulkCreate(List<HashtagRequestDto> requestDtos);

    List<HashtagResponseDto> getAll();

    HashtagResponseDto getById(Long id);

    HashtagResponseDto getByHashtag(String hashtagName);

    HashtagResponseDto updateById(Long id, HashtagRequestDto requestDto);

    HashtagResponseDto patchUpdate(Long id, HashtagPatchRequestDto patchDto);

    void softDelete(Long id);

    void hardDelete(Long id);
}
