// HashtagTierResponseDto.java
package com.server.loop.dto.responseDto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HashtagTierResponseDto {
    private Long id;
    private String tierName;
    private Integer tierNumber;
    private int hashtagCount;
}