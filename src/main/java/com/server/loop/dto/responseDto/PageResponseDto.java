package com.server.loop.dto.responseDto;

import java.time.LocalDateTime;

import com.server.loop.common.constant.Status;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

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
    private Status status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
