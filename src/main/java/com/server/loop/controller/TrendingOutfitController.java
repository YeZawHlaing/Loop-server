package com.server.loop.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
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

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TrendingOutfitResponseDto> create(
            @RequestParam(value = "userId", required = false) Long userId,
            @Valid @RequestPart("request") TrendingOutfitRequestDto request,
            @RequestPart(value = "file", required = false) MultipartFile outfitImageFile) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(trendingOutfitService.create(userId, request, outfitImageFile));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrendingOutfitResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(trendingOutfitService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<TrendingOutfitResponseDto>> getAll() {
        return ResponseEntity.ok(trendingOutfitService.getAll());
    }

    // Triggered when user selects a post -> trending outfits matching the post's hashtags
    @GetMapping("/match/post/{postId}")
    public ResponseEntity<List<TrendingOutfitResponseDto>> getTrendingByPostHashtags(
            @PathVariable Long postId) {
        return ResponseEntity.ok(trendingOutfitService.getTrendingByPostHashtags(postId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TrendingOutfitResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody TrendingOutfitRequestDto request) {
        return ResponseEntity.ok(trendingOutfitService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        trendingOutfitService.delete(id);
        return ResponseEntity.noContent().build();
    }
}