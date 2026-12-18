package com.server.loop.dto.responseDto;

import com.server.loop.common.constant.VoteType;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoteResponseDto {
    private Long id;
    private VoteType voteType;
    private Long userId;
    private Long trendingOutfitId;
    private int totalVotesForOutfit;
}
