package com.server.loop.dto.requestDto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrendingOutfitRequestDto {

    @NotBlank(message = "Outfit name is required")
    @Size(max = 150)
    private String outfitName;

    @NotBlank(message = "Outfit image is required")
    private String outfitImage;

    @NotBlank(message = "Caption is required")
    private String caption;

    private String description;

    private Long placeId;

    private Long hashtagId;

    private Long bodyTypeId;
}