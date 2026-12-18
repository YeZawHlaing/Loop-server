package com.server.loop.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.server.loop.dto.requestDto.VoteRequestDto;
import com.server.loop.dto.responseDto.VoteResponseDto;
import com.server.loop.service.VoteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/votes")
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;

    @PostMapping("/user/{userId}")
    public ResponseEntity<VoteResponseDto> castOrUpdateVote(
            @PathVariable Long userId,
            @Valid @RequestBody VoteRequestDto request) {
        return ResponseEntity.ok(voteService.castOrUpdateVote(userId, request));
    }

    @DeleteMapping("/user/{userId}/outfit/{trendingOutfitId}")
    public ResponseEntity<Void> removeVote(
            @PathVariable Long userId,
            @PathVariable Long trendingOutfitId) {
        voteService.removeVote(userId, trendingOutfitId);
        return ResponseEntity.noContent().build();
    }
}