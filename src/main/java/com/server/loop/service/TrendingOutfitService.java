package com.server.loop.service;

import com.server.loop.dto.requestDto.TrendingOutfitRequestDto;
import com.server.loop.dto.responseDto.TrendingOutfitResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


public interface TrendingOutfitService {
    TrendingOutfitResponseDto create(Long userId, TrendingOutfitRequestDto request);
    public TrendingOutfitResponseDto create(Long userId, TrendingOutfitRequestDto request, MultipartFile outfitImageFile);
    TrendingOutfitResponseDto getById(Long id);
    List<TrendingOutfitResponseDto> getAll();
    List<TrendingOutfitResponseDto> getTrendingByPostHashtags(Long postId);
    TrendingOutfitResponseDto update(Long id, TrendingOutfitRequestDto request);
    void delete(Long id);
}
