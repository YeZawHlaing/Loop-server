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

public class UserBodyMetricsResponseDto {

    private Double height;
    private Double weight;
    private Double shoulderWidth;
    private Double footSize;
    private String skinTone;
    private String underTone;
    private String skinType;

    private Long userId;
    private Long bodyTypeId;
    private Long hashtagId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
