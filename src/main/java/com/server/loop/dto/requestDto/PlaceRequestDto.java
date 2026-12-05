package com.server.loop.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlaceRequestDto {
    @NotBlank(message = "Place name is required")
    private String placeName;

    private String placeImage;

    @NotNull(message = "Hashtag ID is required")
    private Long hashtagId;
}
