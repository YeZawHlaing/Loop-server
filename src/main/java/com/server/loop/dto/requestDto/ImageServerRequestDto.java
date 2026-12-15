package com.server.loop.dto.requestDto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageServerRequestDto {
    @Size(max = 100, message = "Storage bucket must not exceed 100 characters")
    private String storageBucket;

    @Positive(message = "Uploaded by user ID must be positive")
    private Long uploadedByUserId;
}
