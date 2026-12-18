package com.server.loop.dto.requestDto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequestDto {

    @NotBlank(message = "Username is required")
    @Size(max = 50)
    private String username;

    @Email(message = "Invalid email format")
    @Size(max = 100)
    private String email;

    private String password;

    private Long telegramUserId;

    @Size(max = 100)
    private String telegramUsername;

    private Long roleId;
}