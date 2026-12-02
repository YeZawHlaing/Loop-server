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

public class BodyTypeRequestDto {

    @NotBlank(message = "Body type name is required")
    @Size(max = 100, message = "Body type name must not exceed 100 characters")
    private String bodyTypeName;

    
    // @NotNull(message = "Hashtag ID is required")
    // @Positive(message = "Hashtag ID must be positive")
    private Long hashtagId;

}
