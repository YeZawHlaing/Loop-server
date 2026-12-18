package com.server.loop.dto.requestDto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageRequestDto {

    @NotBlank(message = "Page name is required")
    @Size(max = 120)
    private String pageName;

    private String pageImage;

    @Size(max = 30)
    private String viberContact;

    private String socialUrl;

    @Size(max = 30)
    private String hotlineNumber;

    @Email(message = "Invalid email format")
    @Size(max = 100)
    private String email;

    private String address;
}