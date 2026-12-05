package com.server.loop.controller;

import com.server.loop.dto.requestDto.ClosetItemsRequestDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.server.loop.dto.requestDto.TrendingOutfitRequestDto;
import com.server.loop.dto.responseDto.TrendingOutfitResponseDto;
import com.server.loop.service.TrendingOutfitService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/trending-outfits")
@RequiredArgsConstructor
public class TrendingOutfitController {

    private final TrendingOutfitService trendingOutfitService;

    // Create Trending Outfit
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TrendingOutfitResponseDto> createTrendingOutfit(
            @RequestPart("data") @Valid TrendingOutfitRequestDto requestDto,
            @RequestPart("image") MultipartFile imageFile) {
       return ResponseEntity.status(HttpStatus.CREATED)
               .body(trendingOutfitService.createTrendingOutfit(requestDto,imageFile));

    }

    // Get Trending Outfit By ID
    @GetMapping("/{id}")
    public ResponseEntity<TrendingOutfitResponseDto> getTrendingOutfitById(
            @PathVariable Long id) {

        TrendingOutfitResponseDto response = trendingOutfitService.getTrendingOutfitById(id);

        return ResponseEntity.ok(response);
    }

    // Get All Trending Outfits
    @GetMapping
    public ResponseEntity<List<TrendingOutfitResponseDto>> getAllTrendingOutfits() {

        List<TrendingOutfitResponseDto> response = trendingOutfitService.getAllTrendingOutfits();

        return ResponseEntity.ok(response);
    }

    // Update Trending Outfit
    @PutMapping("/{id}")
    public ResponseEntity<TrendingOutfitResponseDto> updateTrendingOutfit(
            @PathVariable Long id,
            @Valid @RequestBody TrendingOutfitRequestDto requestDto) {

        TrendingOutfitResponseDto response = trendingOutfitService.updateTrendingOutfit(id, requestDto);

        return ResponseEntity.ok(response);
    }

    // Delete Trending Outfit
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrendingOutfit(
            @PathVariable Long id) {

        trendingOutfitService.deleteTrendingOutfit(id);

        return ResponseEntity.noContent().build();
    }
}