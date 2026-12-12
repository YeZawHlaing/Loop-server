package com.server.loop.dto.requestDto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class PageRequestDto {
    @NotBlank(message = "Page name is required")
    @Size(max = 120, message = "Page name must be at most 120 characters")
    private String pageName;

    private String pageImage;

    @Size(max = 30, message = "Viber contact must be at most 30 characters")
    private String viberContact;

    private String socialUrl;

    @Size(max = 30, message = "Hotline number must be at most 30 characters")
    private String hotlineNumber;

    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email must be at most 100 characters")
    private String email;

    private String address;

    @NotNull(message = "Owner user ID is required")
    private Long ownerId;
}
