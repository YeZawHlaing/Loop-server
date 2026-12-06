
package com.server.loop.controller;

import com.server.loop.dto.requestDto.ProfileRequestDto;
import com.server.loop.dto.responseDto.ProfileResponseDto;
import com.server.loop.service.ProfileService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/profiles")
@AllArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    // Create Profile
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileResponseDto> createProfile(
            @Valid @RequestPart("profile") ProfileRequestDto dto,
            @RequestPart(value = "profileImage", required = false)
            MultipartFile profileImage
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(profileService.createProfile(dto, profileImage));
    }


    // Get Profile By ID
    @GetMapping("/{id}")
    public ResponseEntity<ProfileResponseDto> getProfileById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                profileService.getProfileById(id)
        );
    }


    // Get Profile By Name
    @GetMapping("/name/{name}")
    public ResponseEntity<ProfileResponseDto> getProfileByName(
            @PathVariable String name
    ) {
        return ResponseEntity.ok(
                profileService.getProfileByName(name)
        );
    }


    // Update Profile
    @PutMapping(
            value = "/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ProfileResponseDto> updateProfile(
            @PathVariable Long id,
            @Valid @RequestPart("profile") ProfileRequestDto dto,
            @RequestPart(value = "profileImage", required = false)
            MultipartFile profileImage
    ) {

        return ResponseEntity.ok(
                profileService.updateProfile(id, dto, profileImage)
        );
    }


    // Delete Profile
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfile(
            @PathVariable Long id
    ) {
        profileService.deleteProfile(id);

        return ResponseEntity.noContent().build();
    }
}
