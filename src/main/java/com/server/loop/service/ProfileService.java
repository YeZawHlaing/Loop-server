package com.server.loop.service;

import com.server.loop.dto.requestDto.ProfileRequestDto;
import com.server.loop.dto.responseDto.ProfileResponseDto;
import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {

    ProfileResponseDto createProfile(
            ProfileRequestDto requestDto,
            MultipartFile profileImage
    );

    ProfileResponseDto getProfileById(Long id);

    ProfileResponseDto getProfileByName(String name);

    ProfileResponseDto updateProfile(
            Long id,
            ProfileRequestDto requestDto,
            MultipartFile profileImage
    );

    void deleteProfile(Long id);
}
