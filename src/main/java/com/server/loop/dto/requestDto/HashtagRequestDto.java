package com.server.loop.dto.requestDto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HashtagRequestDto {

    @NotBlank(message = "Hashtag name is required")
    @Size(max = 100)
    private String hashtagName; // normalize to lowercase without '#' in service

    @NotNull(message = "Tier ID is required")
    private Long tierId;
}