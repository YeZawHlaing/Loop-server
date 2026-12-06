package com.server.loop.dto.requestDto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDto {

    @Positive(message = "Telegram User ID must be positive")
    private Long telegramUserId;

    @Size(max = 100, message = "Telegram username must not exceed 100 characters")
    private String telegramUsername;

    @NotBlank(message = "UserName is required")
    @Size(max = 50, message = "Username must not exceed 50 characters")
    private String username;

    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    private String password;

    @NotNull(message = "Role ID is requierd")
    @Positive(message = "Role ID must be positive")
    private Long roleId;
}