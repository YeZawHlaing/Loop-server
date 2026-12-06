package com.server.loop.service;

import java.util.List;

import com.server.loop.dto.requestDto.PlaceRequestDto;
import com.server.loop.dto.responseDto.PlaceResponseDto;

public interface PlaceService {

    PlaceResponseDto createPlace(PlaceRequestDto requestDto);

    List<PlaceResponseDto> getAllPlaces();

    PlaceResponseDto getPlaceById(Long id);

    PlaceResponseDto updatePlace(Long id, PlaceRequestDto requestDto);

    void deletePlace(Long id);
}
