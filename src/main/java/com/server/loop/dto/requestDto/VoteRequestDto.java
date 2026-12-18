package com.server.loop.dto.requestDto;


import com.server.loop.common.constant.VoteType;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoteRequestDto {

    @NotNull(message = "Vote type is required")
    private VoteType voteType;

    @NotNull(message = "Trending outfit ID is required")
    private Long trendingOutfitId;
}