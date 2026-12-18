package com.server.loop.dto.requestDto;


import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostRequestDto {

    @NotBlank(message = "Title is required")
    @Size(max = 180)
    private String title;

    private String description;

    private String longString;

    private Long sourceProductId; // optional: link post to a Product

    private Long imageServerId;

    private Set<Long> hashtagIds;
}