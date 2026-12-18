package com.server.loop.dto.responseDto;

import java.util.Set;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostResponseDto {
    private Long id;
    private String title;
    private String description;
    private String longString;
    private Long userId;
    private String username;
    private Long sourceProductId;
    private String sourceProductName;
    private Long imageServerId;
    private Set<HashtagResponseDto> hashtags;
    private int likeCount;
    private int commentCount;
}
