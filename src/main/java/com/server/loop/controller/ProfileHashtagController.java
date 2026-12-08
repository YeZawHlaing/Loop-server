package com.server.loop.controller;

import com.server.loop.dto.requestDto.ProfileHashtagRequestDto;
import com.server.loop.dto.responseDto.ProfileHashtagResponseDto;
import com.server.loop.service.ProfileHashtagService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/profile-hashtags")
@AllArgsConstructor
public class ProfileHashtagController {
    private ProfileHashtagService profileHashtagService;

    // Add hashtag to profile
    @PostMapping
    public ResponseEntity<ProfileHashtagResponseDto> addHashtagToProfile(
            @Valid @RequestBody ProfileHashtagRequestDto requestDto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(profileHashtagService.addHashtagToProfile(requestDto));
    }

    @GetMapping("profile/{profileId}")
    public ResponseEntity<List<ProfileHashtagResponseDto>> getHashtagsByProfileId(
            @PathVariable Long profileId){

        return ResponseEntity.ok(
                profileHashtagService.getHashtagsByProfileId(profileId)
        );
    }

    @DeleteMapping("profile/{profileId}/hashtag/{hashtagId}")
    public ResponseEntity<Void> removeHashtagFromProfile(
            @PathVariable("profileId") Long profileId,
            @PathVariable("hashtagId") Long hashtagId){

        profileHashtagService.removeHashtagFromProfile(profileId, hashtagId);
        return ResponseEntity.noContent().build();
    }
}
