package com.server.loop.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@Builder
@RequiredArgsConstructor
@AllArgsConstructor

public class NotificationRequestDto {
    @NotBlank(message = "Notification text is required")
    @Size(max = 255, message = "Notification text must not exceed 255 characters")
    private String text;

    @NotNull(message = "User ID is required")
    private Long userId;
}
