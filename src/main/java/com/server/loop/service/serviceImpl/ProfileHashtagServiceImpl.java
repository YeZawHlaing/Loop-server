package com.server.loop.service.serviceImpl;

import com.server.loop.dto.requestDto.ProfileHashtagRequestDto;
import com.server.loop.dto.responseDto.ProfileHashtagResponseDto;
import com.server.loop.dto.responseDto.ProfileResponseDto;
import com.server.loop.models.Hashtag;
import com.server.loop.models.Profile;
import com.server.loop.models.ProfileHashtag;
import com.server.loop.repositories.HashtagRepository;
import com.server.loop.repositories.ProfileHashtagRepository;
import com.server.loop.repositories.ProfileRepository;
import com.server.loop.service.ProfileHashtagService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class ProfileHashtagServiceImpl implements ProfileHashtagService {
    private final ProfileHashtagRepository profileHashtagRepository;
    private final ProfileRepository profileRepository;
    private final HashtagRepository hashtagRepository;

    @Override
    public ProfileHashtagResponseDto addHashtagToProfile(ProfileHashtagRequestDto requestDto) {

//        find profile
        Profile profile = profileRepository.findById(requestDto.getProfileId()).orElseThrow(() -> new EntityNotFoundException(
                "Profile not found with ID: " + requestDto.getProfileId()
        ));


//        find hashtag
        Hashtag hashtag = hashtagRepository.findById(requestDto.getHashtagId()).orElseThrow(() -> new EntityNotFoundException(
                "Hashtag not found with ID: " + requestDto.getHashtagId()));
        System.out.println("hashtag"+hashtag);

//       check whether this relationship already exits or not
        if (profileHashtagRepository.existsByProfile_IdAndHashtag_Id(
                requestDto.getProfileId(),
                requestDto.getHashtagId())) {

            throw new IllegalStateException(
                    "This hashtag is already assigned to this profile"
            );
        }

        // Create the relationship
        ProfileHashtag profileHashtag = ProfileHashtag.builder()
                .profile(profile)
                .hashtag(hashtag)
                .build();

        // Save the relationship
        ProfileHashtag savedProfileHashtag =
                profileHashtagRepository.save(profileHashtag);

        return toResponseDto(savedProfileHashtag);

    }

    @Override
    public List<ProfileHashtagResponseDto> getHashtagsByProfileId(Long profileId) {

// check profile already exits or not
        if (!profileRepository.existsById(profileId)) {
            throw new EntityNotFoundException(
                    "Profile not found with ID: " + profileId
            );
        }

        // Get all profile hashtags
        List<ProfileHashtag> profileHashtags =
                profileHashtagRepository.findAllByProfile_Id(profileId);

        // Convert entities into response DTOs
        return profileHashtags.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    public void removeHashtagFromProfile(Long profileId, Long hashtagId) {

        // Find the relationship
        ProfileHashtag profileHashtag =
                profileHashtagRepository
                        .findByProfile_IdAndHashtag_Id(profileId, hashtagId)
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Profile hashtag relationship not found"
                        ));

        // Remove the relationship
        profileHashtagRepository.delete(profileHashtag);
    }


    // Convert ProfileHashtag entity into Response DTO
    private ProfileHashtagResponseDto toResponseDto(
            ProfileHashtag profileHashtag) {

        return ProfileHashtagResponseDto.builder()
                .profileHashtagId(profileHashtag.getId())
                .profileId(profileHashtag.getProfile().getId())
                .hashtagId(profileHashtag.getHashtag().getId())
                .hashtagName(profileHashtag.getHashtag().getHashtagName())
                .build();
    }
}
