package com.server.loop.service;


import com.server.loop.dto.requestDto.VoteRequestDto;
import com.server.loop.dto.responseDto.VoteResponseDto;

public interface VoteService {
    VoteResponseDto castOrUpdateVote(Long userId, VoteRequestDto request);
    void removeVote(Long userId, Long trendingOutfitId);
}
