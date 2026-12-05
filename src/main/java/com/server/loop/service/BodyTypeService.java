package com.server.loop.service;

import java.util.List;

import com.server.loop.dto.requestDto.BodyTypeRequestDto;
import com.server.loop.dto.responseDto.BodyTypeResponseDto;

public interface BodyTypeService {

    BodyTypeResponseDto createBodyType(BodyTypeRequestDto requestDto);

    // Get body type by ID
    BodyTypeResponseDto getBodyTypeById(Long id);

    // Get body type by name
    BodyTypeResponseDto getBodyTypeByName(String bodyTypeName);

    List<BodyTypeResponseDto> getAllBodyTypes();

    BodyTypeResponseDto updateBodyType(
            Long id, BodyTypeRequestDto requestDto);

    void deleteBodyType(Long id);
}
