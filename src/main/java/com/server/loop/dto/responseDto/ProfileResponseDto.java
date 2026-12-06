package com.server.loop.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponseDto {

    private Long profileId;
    private Long userId;

    private String bio;
    private String profileName;
    private String profileImage;

    private Double weight;
    private Double height;

    private String bodyType;
    private LocalDate dateOfBirth;
    private String gender;
}
