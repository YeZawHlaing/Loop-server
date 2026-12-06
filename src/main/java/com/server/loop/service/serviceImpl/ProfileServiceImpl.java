
package com.server.loop.service.serviceImpl;

import com.server.loop.dto.requestDto.ProfileRequestDto;
import com.server.loop.dto.responseDto.ProfileResponseDto;
import com.server.loop.models.Profile;
import com.server.loop.models.User;
import com.server.loop.repositories.ProfileRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.ProfileService;
import com.server.loop.service.R2StorageService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

import lombok.AllArgsConstructor;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@AllArgsConstructor
@Transactional
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final R2StorageService r2StorageService;

    private static final String PROFILE_FOLDER = "profiles";


    // Create Profile
    @Override
    public ProfileResponseDto createProfile(
            ProfileRequestDto requestDto,
            MultipartFile profileImage
    ) {

        // Find user
        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found")
                );

        // Check whether user already has a profile
        if (profileRepository.existsByUser_Id(requestDto.getUserId())) {
            throw new IllegalStateException("User already has a profile");
        }

        // Upload profile image to R2
        String uploadedImageUrl = null;

        if (profileImage != null && !profileImage.isEmpty()) {
            uploadedImageUrl = r2StorageService.uploadImage(
                    profileImage,
                    PROFILE_FOLDER
            );
        }

        // Create Profile entity
        Profile profile = new Profile();

        profile.setBio(requestDto.getBio());
        profile.setProfileName(requestDto.getProfileName().trim());
        profile.setProfileImage(uploadedImageUrl);
        profile.setDateOfBirth(requestDto.getDateOfBirth());
        profile.setGender(requestDto.getGender());
        profile.setUser(user);

        // Save Profile
        Profile savedProfile = profileRepository.save(profile);

        return toResponseDto(savedProfile);
    }


    // Get Profile By ID
    @Override
    public ProfileResponseDto getProfileById(Long id) {

        Profile profile = profileRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Profile not found with ID: " + id
                        )
                );

        return toResponseDto(profile);
    }


    // Get Profile By Name
    @Override
    public ProfileResponseDto getProfileByName(String name) {

        Profile profile = profileRepository
                .findByProfileNameIgnoreCase(name.trim())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Profile not found with name: " + name
                        )
                );

        return toResponseDto(profile);
    }


    // Update Profile
    @Override
    public ProfileResponseDto updateProfile(
            Long id,
            ProfileRequestDto dto,
            MultipartFile profileImage
    ) {

        // Find existing profile
        Profile profile = profileRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Profile not found with ID: " + id
                        )
                );

        // Update profile information
        profile.setBio(dto.getBio());
        profile.setProfileName(dto.getProfileName().trim());
        profile.setDateOfBirth(dto.getDateOfBirth());
        profile.setGender(dto.getGender());

        // Replace profile image if a new image is provided
        if (profileImage != null && !profileImage.isEmpty()) {

            String oldImageUrl = profile.getProfileImage();

            // Upload new image to R2
            String uploadedImageUrl = r2StorageService.uploadImage(
                    profileImage,
                    PROFILE_FOLDER
            );

            // Update profile image URL
            profile.setProfileImage(uploadedImageUrl);

            // Delete old image from R2 after successful upload
            if (oldImageUrl != null && !oldImageUrl.isBlank()) {
                r2StorageService.deleteByUrl(oldImageUrl);
            }
        }

        // Save updated Profile
        Profile updatedProfile = profileRepository.save(profile);

        return toResponseDto(updatedProfile);
    }


    // Delete Profile
    @Override
    public void deleteProfile(Long id) {

        Profile profile = profileRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Profile not found with ID: " + id
                        )
                );

        // Delete profile image from R2
        String profileImageUrl = profile.getProfileImage();

        if (profileImageUrl != null && !profileImageUrl.isBlank()) {
            r2StorageService.deleteByUrl(profileImageUrl);
        }

        // Delete profile from database
        profileRepository.delete(profile);
    }


    // Map Profile Entity to Response DTO
    private ProfileResponseDto toResponseDto(Profile profile) {

        ProfileResponseDto response =
                modelMapper.map(profile, ProfileResponseDto.class);

        response.setProfileId(profile.getId());

        response.setUserId(
                profile.getUser() != null
                        ? profile.getUser().getId()
                        : null
        );

        return response;
    }
}
