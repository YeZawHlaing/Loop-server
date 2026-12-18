// UserResponseDto.java
package com.server.loop.dto.responseDto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto {
    private Long id;
    private String username;
    private String email;
    private boolean emailVerified;
    private Long telegramUserId;
    private String telegramUsername;
    private Long roleId;
    private String roleName;
}