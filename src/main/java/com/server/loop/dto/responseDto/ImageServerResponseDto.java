package com.server.loop.dto.responseDto;


import java.util.List;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImageServerResponseDto {
    private Long id;
    private String storageBucket;
    private String image1;
    private String image2;
    private String image3;
    private String image4;
    private String image5;
    private List<String> imageUrls;
    private Long uploadedByUserId;
    private String uploadedByUsername;
}
