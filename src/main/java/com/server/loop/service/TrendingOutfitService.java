package com.server.loop.service;

import java.util.List;

import com.server.loop.dto.requestDto.TrendingOutfitRequestDto;
import com.server.loop.dto.responseDto.TrendingOutfitResponseDto;
import org.springframework.web.multipart.MultipartFile;

public interface TrendingOutfitService {

    TrendingOutfitResponseDto createTrendingOutfit(TrendingOutfitRequestDto requestDto, MultipartFile imageFile);

    TrendingOutfitResponseDto getTrendingOutfitById(Long id);

    List<TrendingOutfitResponseDto> getAllTrendingOutfits();

    TrendingOutfitResponseDto updateTrendingOutfit(Long id, TrendingOutfitRequestDto requestDto);

    void deleteTrendingOutfit(Long id);

}
