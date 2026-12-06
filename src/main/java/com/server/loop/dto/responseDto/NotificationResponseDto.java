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

public class NotificationResponseDto {
    private Long id;

    private String text;

    private boolean isRead;

    private Long userId;

    private Status status;

}
