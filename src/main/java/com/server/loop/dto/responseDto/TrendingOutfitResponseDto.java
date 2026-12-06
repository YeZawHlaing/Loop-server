package com.server.loop.dto.responseDto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class TrendingOutfitResponseDto {

    private Long id;

    private String outfitName;

    private String outfitImage;

    private String caption;

    private String description;

    private Long placeId;

    private Long hashtagId;

    private Long bodyTypeId;

    private Long userId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
