package com.server.loop.service;

import com.server.loop.dto.requestDto.ProfileHashtagRequestDto;
import com.server.loop.dto.responseDto.ProfileHashtagResponseDto;
import com.server.loop.dto.responseDto.ProfileResponseDto;

import java.util.List;

public interface ProfileHashtagService {

    ProfileHashtagResponseDto addHashtagToProfile(
            ProfileHashtagRequestDto requestDto
    );

    List<ProfileHashtagResponseDto> getHashtagsByProfileId(Long profileId);

    void removeHashtagFromProfile(
            Long profileId,
            Long hashtagId
    );
}
