package com.server.loop.dto.responseDto;


import com.server.loop.common.constant.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HashtagTierResponseDto {

    private Long id;
    private String tierName;
    private Integer tierNumber;
    private Status status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}