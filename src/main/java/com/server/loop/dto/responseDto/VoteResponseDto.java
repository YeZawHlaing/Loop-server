package com.server.loop.dto.responseDto;

import com.server.loop.common.constant.Status;
import com.server.loop.common.constant.VoteType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class VoteResponseDto {

    private Long id;

    private VoteType voteType;

    private Long userId;

    private Long trendingOutfitId;

    private Status status;
}
