package com.server.loop.service;

import java.util.List;

import com.server.loop.dto.requestDto.VoteRequestDto;
import com.server.loop.dto.responseDto.VoteResponseDto;

public interface VoteService {
    VoteResponseDto createVote(VoteRequestDto requestDto);

    List<VoteResponseDto> getAllVotes();

    VoteResponseDto getVoteById(Long id);

    VoteResponseDto updateVote(Long id, VoteRequestDto requestDto);

    void deleteVote(Long id);
}
