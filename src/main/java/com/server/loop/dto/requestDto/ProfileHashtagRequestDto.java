package com.server.loop.dto.requestDto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileHashtagRequestDto {

    @NotNull(message = "Profile ID is required")
    @Positive(message = "Profile ID must be positive")
    private Long profileId;

    @NotNull(message = "Hashtag ID is required")
    @Positive(message = "Hashtag ID must be positive")
    private Long hashtagId;
}

