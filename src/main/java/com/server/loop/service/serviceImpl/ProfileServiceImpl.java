package com.server.loop.service.serviceImpl;

import com.server.loop.dto.requestDto.ProfileRequestDto;
import com.server.loop.dto.responseDto.ProfileResponseDto;
import com.server.loop.models.Profile;
import com.server.loop.repositories.ProfileRepository;
import com.server.loop.repositories.RoleRepository;
import com.server.loop.service.ProfileService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.Locale;


@Service
@AllArgsConstructor
@Transactional
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final ModelMapper modelMapper;

    @Override
    public ProfileResponseDto createProfile(final ProfileRequestDto requestDto) {
        final String normalizeBio = requestDto.getBio().trim().toUpperCase();
        final String normalizeProfileName = requestDto.getProfileName().trim().toUpperCase();
        final String normalizeProfileImage = requestDto.getProfileImage();
        final double normalizeWeight = requestDto.getWeight();
        final double normalizeHeight = requestDto.getHeight();
        final String normalizeBodyType = requestDto.getBodyType().trim().toUpperCase();

        final Profile profile = modelMapper.map(requestDto, Profile.class);
        profile.setProfileName(normalizeProfileName);
        return null;
    }

    @Override
    public ProfileResponseDto getProfileById(Long id) {
        return null;
    }

    @Override
    public ProfileResponseDto getProfileByName(String name) {
        return null;
    }

    @Override
    public ProfileResponseDto updateProfile(Long id, ProfileRequestDto dto) {
        return null;
    }

    @Override
    public void deleteProfile(Long id) {

    }
}
