package com.server.loop.dto.requestDto;


import jakarta.validation.constraints.Min;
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
public class HashtagTierRequestDto {

    @NotBlank(message = "Tier name is required")
    @Size(max = 100, message = "Tier name must be at most 100 characters")
    private String tierName;

    @NotNull(message = "Tier number is required")
    @Min(value = 1, message = "Tier number must be at least 1")
    private Integer tierNumber;
}
