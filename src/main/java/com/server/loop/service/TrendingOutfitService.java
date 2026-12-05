package com.server.loop.service;

import java.util.List;

import com.server.loop.dto.requestDto.TrendingOutfitRequestDto;
import com.server.loop.dto.responseDto.TrendingOutfitResponseDto;

public interface TrendingOutfitService {

    TrendingOutfitResponseDto createTrendingOutfit(TrendingOutfitRequestDto requestDto);

    TrendingOutfitResponseDto getTrendingOutfitById(Long id);

    List<TrendingOutfitResponseDto> getAllTrendingOutfits();

    TrendingOutfitResponseDto updateTrendingOutfit(Long id, TrendingOutfitRequestDto requestDto);

    void deleteTrendingOutfit(Long id);

}
