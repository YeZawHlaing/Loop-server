package com.server.loop.dto.requestDto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HashtagPatchRequestDto {

    @Size(min = 1, max = 100, message = "Hashtag name must be between 1 and 100 characters")
    private String hashtagName;

    private Long tierId;
}
