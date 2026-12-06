package com.server.loop.dto.requestDto;

import com.server.loop.models.ProfileHashtag;
import com.server.loop.models.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileRequestDto {

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    private Long userId;

    @Size(max = 500)
    private String bio;

    @NotBlank(message = "profile name is required")
    @Size(max = 50, message = "profile name must not exceed 50 characters")
    private String profileName;

    private String profileImage;

    @Positive
    private double weight;

    @Positive
    private double height;

    private String body_type;
    private LocalDate dateOfBirth;
    private String gender;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;




}
