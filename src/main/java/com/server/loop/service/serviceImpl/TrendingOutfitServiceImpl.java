
package com.server.loop.service.serviceImpl;

import java.util.List;

import com.server.loop.service.R2StorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.server.loop.dto.requestDto.TrendingOutfitRequestDto;
import com.server.loop.dto.responseDto.TrendingOutfitResponseDto;
import com.server.loop.models.TrendingOutfit;
import com.server.loop.repositories.BodyTypeRepository;
import com.server.loop.repositories.HashtagRepository;
import com.server.loop.repositories.PlaceRepository;
import com.server.loop.repositories.TrendingOutfitRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.TrendingOutfitService;

import com.server.loop.common.constant.Status;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional
public class TrendingOutfitServiceImpl implements TrendingOutfitService {

        private final TrendingOutfitRepository trendingOutfitRepository;
        private final UserRepository userRepository;
        private final PlaceRepository placeRepository;
        private final HashtagRepository hashtagRepository;
        private final BodyTypeRepository bodyTypeRepository;
        private final R2StorageService r2StorageService;


        // Create Trending Outfit
        @Override
        public TrendingOutfitResponseDto createTrendingOutfit(
                        TrendingOutfitRequestDto requestDto,  MultipartFile imageFile) {

                String uploadedImageUrl = r2StorageService.uploadImage(imageFile, "trending-outfits");

                TrendingOutfit trendingOutfit = new TrendingOutfit();

                trendingOutfit.setOutfitName(requestDto.getOutfitName());
                trendingOutfit.setOutfitImage(uploadedImageUrl);
                trendingOutfit.setCaption(requestDto.getCaption());
                trendingOutfit.setDescription(requestDto.getDescription());

                // Set User only when userId is provided
                if (requestDto.getUserId() != null) {
                        trendingOutfit.setUser(
                                        userRepository.findById(requestDto.getUserId())
                                                        .orElseThrow(() -> new EntityNotFoundException(
                                                                        "User not found")));
                }

                // Set Place only when placeId is provided
                if (requestDto.getPlaceId() != null) {
                        trendingOutfit.setPlace(
                                        placeRepository.findById(requestDto.getPlaceId())
                                                        .orElseThrow(() -> new EntityNotFoundException(
                                                                        "Place not found")));
                }

                // Set Hashtag only when hashtagId is provided
                if (requestDto.getHashtagId() != null) {
                        trendingOutfit.setHashtag(
                                        hashtagRepository.findById(requestDto.getHashtagId())
                                                        .orElseThrow(() -> new EntityNotFoundException(
                                                                        "Hashtag not found")));
                }

                // Set BodyType only when bodyTypeId is provided
                if (requestDto.getBodyTypeId() != null) {
                        trendingOutfit.setBodyType(
                                        bodyTypeRepository.findById(requestDto.getBodyTypeId())
                                                        .orElseThrow(() -> new EntityNotFoundException(
                                                                        "Body Type not found")));
                }

                TrendingOutfit savedOutfit = trendingOutfitRepository.save(trendingOutfit);

                return mapToResponseDto(savedOutfit);
        }

        // Get Trending Outfit By ID
        @Override
        @Transactional(readOnly = true)
        public TrendingOutfitResponseDto getTrendingOutfitById(Long id) {

                TrendingOutfit trendingOutfit = trendingOutfitRepository
                                .findByIdAndStatus(id, Status.ACTIVE)
                                .orElseThrow(() -> new EntityNotFoundException("Trending Outfit not found"));

                return mapToResponseDto(trendingOutfit);

        }

        // Get All Trending Outfits
        @Override
        @Transactional(readOnly = true)
        public List<TrendingOutfitResponseDto> getAllTrendingOutfits() {

                return trendingOutfitRepository
                                .findAllByStatus(Status.ACTIVE)
                                .stream()
                                .map(this::mapToResponseDto)
                                .toList();

        }

        // Update Trending Outfit
        @Override
        public TrendingOutfitResponseDto updateTrendingOutfit(
                        Long id, TrendingOutfitRequestDto requestDto) {

                TrendingOutfit trendingOutfit = trendingOutfitRepository
                                .findById(id)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Trending Outfit not found"));

                trendingOutfit.setOutfitName(requestDto.getOutfitName());
                trendingOutfit.setOutfitImage(requestDto.getOutfitImage());
                trendingOutfit.setCaption(requestDto.getCaption());
                trendingOutfit.setDescription(requestDto.getDescription());

                // Update User
                trendingOutfit.setUser(
                                requestDto.getUserId() != null
                                                ? userRepository.findById(requestDto.getUserId())
                                                                .orElseThrow(() -> new EntityNotFoundException(
                                                                                "User not found"))
                                                : null);

                // Update Place
                trendingOutfit.setPlace(
                                requestDto.getPlaceId() != null
                                                ? placeRepository.findById(requestDto.getPlaceId())
                                                                .orElseThrow(() -> new EntityNotFoundException(
                                                                                "Place not found"))
                                                : null);

                // Update Hashtag
                trendingOutfit.setHashtag(
                                requestDto.getHashtagId() != null
                                                ? hashtagRepository.findById(requestDto.getHashtagId())
                                                                .orElseThrow(() -> new EntityNotFoundException(
                                                                                "Hashtag not found"))
                                                : null);

                // Update BodyType
                trendingOutfit.setBodyType(
                                requestDto.getBodyTypeId() != null
                                                ? bodyTypeRepository.findById(requestDto.getBodyTypeId())
                                                                .orElseThrow(() -> new EntityNotFoundException(
                                                                                "Body Type not found"))
                                                : null);

                TrendingOutfit savedOutfit = trendingOutfitRepository.save(trendingOutfit);

                return mapToResponseDto(savedOutfit);
        }

        // Delete Trending Outfit (Soft Delete)
        @Override
        public void deleteTrendingOutfit(Long id) {

                TrendingOutfit trendingOutfit = trendingOutfitRepository
                                .findById(id)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Trending Outfit not found"));

                trendingOutfit.delete();

                trendingOutfitRepository.save(trendingOutfit);
        }

        // Convert Entity to Response DTO
        private TrendingOutfitResponseDto mapToResponseDto(
                        TrendingOutfit trendingOutfit) {

                return TrendingOutfitResponseDto.builder()
                                .id(trendingOutfit.getId())
                                .outfitName(trendingOutfit.getOutfitName())
                                .outfitImage(trendingOutfit.getOutfitImage())
                                .caption(trendingOutfit.getCaption())
                                .description(trendingOutfit.getDescription())
                                .userId(
                                                trendingOutfit.getUser() != null
                                                                ? trendingOutfit.getUser().getId()
                                                                : null)
                                .placeId(
                                                trendingOutfit.getPlace() != null
                                                                ? trendingOutfit.getPlace().getId()
                                                                : null)
                                .hashtagId(
                                                trendingOutfit.getHashtag() != null
                                                                ? trendingOutfit.getHashtag().getId()
                                                                : null)
                                .bodyTypeId(
                                                trendingOutfit.getBodyType() != null
                                                                ? trendingOutfit.getBodyType().getId()
                                                                : null)
                                .createdAt(trendingOutfit.getCreatedAt())
                                .updatedAt(trendingOutfit.getUpdatedAt())
                                .build();
        }
}