package com.server.loop.dto.responseDto;

import java.util.Set;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponseDto {
    private Long id;
    private String productName;
    private String description;
    private int quantity;
    private int price;
    private Double minHeight;
    private Double maxHeight;
    private Double minWeight;
    private Double maxWeight;
    private Long pageId;
    private String pageName;
    private Long imageServerId;
    private Set<HashtagResponseDto> hashtags;
}