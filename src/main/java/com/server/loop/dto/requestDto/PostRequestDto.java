
package com.server.loop.dto.requestDto;

import java.util.Set;

import jakarta.validation.constraints.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostRequestDto {

    @NotNull(message = "Title is required")
    @Size(max = 180, message = "Title must not exceed 180 characters")
    private String title;

    private String description;

    private String longString;

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    private Long userId;

    @NotNull(message = "Image Server ID is required")
    @Positive(message = "Image Server ID must be positive")
    private Long imageServerId;

    @NotEmpty(message = "At least one hashtag is required")
    private Set<@NotNull @Positive Long> hashtagIds;
}
