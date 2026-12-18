package com.server.loop.dto.responseDto;


import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HashtagResponseDto {
    private Long id;
    private String hashtagName;
    private Long tierId;
    private String tierName;
    private Integer tierNumber;
}