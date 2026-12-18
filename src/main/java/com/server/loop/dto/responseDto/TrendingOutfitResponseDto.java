package com.server.loop.dto.responseDto;


import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrendingOutfitResponseDto {
    private Long id;
    private String outfitName;
    private String outfitImage;
    private String caption;
    private String description;
    private Double trendingScore;
    private Long userId;
    private String username;
    private Long placeId;
    private Long hashtagId;
    private String hashtagName;
    private Long bodyTypeId;
    private int voteCount;
}