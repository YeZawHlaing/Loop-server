package com.server.loop.service;

import com.server.loop.dto.requestDto.ProfileRequestDto;
import com.server.loop.dto.responseDto.ProfileResponseDto;

public interface ProfileService {

    ProfileResponseDto createProfile(ProfileRequestDto dto);

    ProfileResponseDto getProfileById(Long id);

    ProfileResponseDto getProfileByName(String name);

    ProfileResponseDto updateProfile(Long id , ProfileRequestDto dto);

    void deleteProfile(Long id);
}
