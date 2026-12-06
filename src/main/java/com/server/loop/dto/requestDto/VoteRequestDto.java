package com.server.loop.dto.requestDto;

import com.server.loop.common.constant.VoteType;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoteRequestDto {

    @NotNull(message = "Vote type is required")
    private VoteType voteType;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Trending Outfit ID is required")
    private Long trendingOutfitId;
}
