package com.server.loop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import com.server.loop.dto.requestDto.TrendingOutfitRequestDto;
import com.server.loop.dto.responseDto.TrendingOutfitResponseDto;
import com.server.loop.service.TrendingOutfitService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/trending-outfits")
@RequiredArgsConstructor
public class TrendingOutfitController {

    private final TrendingOutfitService trendingOutfitService;

    // Create Trending Outfit
    @PostMapping
    public ResponseEntity<TrendingOutfitResponseDto> createTrendingOutfit(
            @Valid @RequestBody TrendingOutfitRequestDto requestDto) {

        TrendingOutfitResponseDto response = trendingOutfitService.createTrendingOutfit(requestDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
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