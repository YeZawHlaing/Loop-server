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

public class ClosetItemsResponseDto {

    private Long id;
    private String closetImage;
    private String color;
    private Integer quantity;

    private Long userId;
    private Long hashtagId;
    private Long trendingOutfitId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
