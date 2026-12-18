// HashtagTierRequestDto.java
package com.server.loop.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HashtagTierRequestDto {

    @NotBlank(message = "Tier name is required")
    @Size(max = 100)
    private String tierName;

    @NotNull(message = "Tier number is required")
    private Integer tierNumber;
}