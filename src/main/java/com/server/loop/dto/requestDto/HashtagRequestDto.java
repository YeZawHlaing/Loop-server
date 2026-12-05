package com.server.loop.dto.requestDto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HashtagRequestDto {

    @NotBlank(message = "Hashtag name is required")
    @Size(max = 100, message = "Hashtag name must be at most 100 characters")
    private String hashtagName;

    @NotNull(message = "Tier ID is required")
    private Long tierId;
}