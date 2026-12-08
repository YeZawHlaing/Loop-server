
package com.server.loop.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileHashtagResponseDto {

    private Long profileHashtagId;

    private Long profileId;

    private Long hashtagId;

    private String hashtagName;
}
