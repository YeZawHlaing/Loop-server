package com.server.loop.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class ClosetItemsRequestDto {

    @NotBlank(message = "Closet image is required")
    private String closetImage;

    @NotBlank(message = "Color is required")
    @Size(max = 100, message = "Color must not exceed 100 characters")
    private String color;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID is must be greater than zero")
    private Long userId;

    // Optional Relationship
    private Long hashtagId;

    private Long trendingOutfitId;

}
