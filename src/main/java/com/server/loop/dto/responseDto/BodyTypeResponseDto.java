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

public class BodyTypeResponseDto {
    private Long id;
    private String bodyTypeName;
    private Long hashtagId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
