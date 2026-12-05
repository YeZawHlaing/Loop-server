package com.server.loop.dto.requestDto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class UserBodyMetricsRequestDto {

    @Positive(message = "Height must be positive")
    private Double height;

    @Positive(message = "Weight must be positive")
    private Double weight;

    @Positive(message = "Shoulder Width must be positive")
    private Double shoulderWidth;

    @Positive(message = "Foot Size must be positive")
    private Double footSize;

    @Size(max = 50, message = "Skin Tone must not exceed 50 characters")
    private String skinTone;

    @Size(max = 50, message = "Under Tone must not exceed 50 characters")
    private String underTone;

    @Size(max = 50, message = "Skin Type must not exceed 50 characters")
    private String skinType;

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    private Long userId;

    @Positive(message = "Body Type ID must be positive")
    private Long bodyTypeId;

    @Positive(message = "Hashtag ID must be positive")
    private Long hashtagId;

}
