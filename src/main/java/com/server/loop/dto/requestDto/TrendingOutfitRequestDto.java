package com.server.loop.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class TrendingOutfitRequestDto {

    @NotBlank(message = "Outfit name is required")
    @Size(max = 255, message = "Outfit name must be not exceed 255 characters")
    private String outfitName;

    @NotBlank(message = "Outfit image is required")
    private String outfitImage;

    @NotBlank(message = "Caption is required")
    private String caption;

    private String description;

    private Long placeId;

    private Long hashtagId;

    private Long bodyTypeId;

    private Long userId;

}
