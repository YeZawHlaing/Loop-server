package com.server.loop.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostResponseDto {

    private Long postId;

    private String title;

    private String description;

    private String longString;

    private Long userId;

    private Long imageServerId;

    private Set<Long> hashtagIds;
}
