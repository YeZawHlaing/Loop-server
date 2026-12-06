package com.server.loop.dto.requestDto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileRequestDto {

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    private Long userId;

    @Size(max = 500, message = "bio must not exceed 500 characters")
    private String bio;

    @NotBlank(message = "profile name is required")
    @Size(max = 50, message = "profile name must not exceed 50 characters")
    private String profileName;

    private String profileImage;

    @NotNull(message = "weight is required")
    @Positive(message = "weight must be positive")
    private Double weight;

    @NotNull(message = "height is required")
    @Positive(message = "height must be positive")
    private Double height;

    private String bodyType;

    @Past(message = "date of birth must be in the past")
    private LocalDate dateOfBirth;

    private String gender;
}