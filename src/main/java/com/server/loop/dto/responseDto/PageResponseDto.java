package com.server.loop.dto.responseDto;


import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageResponseDto {
    private Long id;
    private String pageName;
    private String pageImage;
    private String viberContact;
    private String socialUrl;
    private String hotlineNumber;
    private String email;
    private String address;
    private Long ownerId;
    private String ownerUsername;
    private int productCount;
}
