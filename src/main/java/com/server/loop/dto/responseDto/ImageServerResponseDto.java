package com.server.loop.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageServerResponseDto {

    private Long imageServerId;

    private String storageBucket;

    private String image1;

    private String image2;

    private String image3;

    private String image4;

    private String image5;

    private List<String> imageUrls;

    private Long uploadedByUserId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime DeletedAt;
}
