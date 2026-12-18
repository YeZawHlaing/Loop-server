package com.server.loop.service.serviceImpl;


import java.util.List;

import com.server.loop.common.exception.ResourceNotFoundException;
import com.server.loop.dto.requestDto.TrendingOutfitRequestDto;
import com.server.loop.dto.responseDto.TrendingOutfitResponseDto;
import com.server.loop.service.R2StorageService;
import com.server.loop.service.TrendingOutfitService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.server.loop.models.Hashtag;
import com.server.loop.models.TrendingOutfit;
import com.server.loop.models.User;
import com.server.loop.repositories.BodyTypeRepository;
import com.server.loop.repositories.HashtagRepository;
import com.server.loop.repositories.PlaceRepository;
import com.server.loop.repositories.TrendingOutfitRepository;
import com.server.loop.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TrendingOutfitServiceImpl implements TrendingOutfitService {

        private final TrendingOutfitRepository trendingOutfitRepository;
        private final UserRepository userRepository;
        private final HashtagRepository hashtagRepository;
        private final PlaceRepository placeRepository;
        private final BodyTypeRepository bodyTypeRepository;
        private final R2StorageService r2StorageService;


        @Override
        @Transactional
        public TrendingOutfitResponseDto create(Long userId, TrendingOutfitRequestDto request) {
                return create(userId, request, null);
        }

        @Transactional
        public TrendingOutfitResponseDto create(Long userId, TrendingOutfitRequestDto request, MultipartFile outfitImageFile) {
                User user = userId != null
                        ? userRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId))
                        : null;

                String outfitImageUrl = request.getOutfitImage();
                if (outfitImageFile != null && !outfitImageFile.isEmpty()) {
                        outfitImageUrl = r2StorageService.uploadImage(outfitImageFile, "trending-outfits");
                }

                TrendingOutfit outfit = TrendingOutfit.builder()
                        .outfitName(request.getOutfitName())
                        .outfitImage(outfitImageUrl)
                        .caption(request.getCaption())
                        .description(request.getDescription())
                        .trendingScore(0.0)
                        .user(user)
                        .hashtag(resolveHashtag(request.getHashtagId()))
                        .place(request.getPlaceId() != null
                                ? placeRepository.findById(request.getPlaceId()).orElse(null)
                                : null)
                        .bodyType(request.getBodyTypeId() != null
                                ? bodyTypeRepository.findById(request.getBodyTypeId()).orElse(null)
                                : null)
                        .build();
                return toDto(trendingOutfitRepository.save(outfit));
        }


        @Override
        public TrendingOutfitResponseDto getById(Long id) {
                return toDto(findOutfit(id));
        }

        @Override
        public List<TrendingOutfitResponseDto> getAll() {
                return trendingOutfitRepository.findAll().stream()
                        .map(this::toDto)
                        .toList();
        }

        // Triggered when user selects a post -> show trending outfits matching the post's hashtags
        @Override
        public List<TrendingOutfitResponseDto> getTrendingByPostHashtags(Long postId) {
                return trendingOutfitRepository.findTrendingByPostHashtags(postId).stream()
                        .map(this::toDto)
                        .toList();
        }

        @Override
        @Transactional
        public TrendingOutfitResponseDto update(Long id, TrendingOutfitRequestDto request) {
                TrendingOutfit outfit = findOutfit(id);
                outfit.setOutfitName(request.getOutfitName());
                outfit.setOutfitImage(request.getOutfitImage());
                outfit.setCaption(request.getCaption());
                outfit.setDescription(request.getDescription());
                outfit.setHashtag(resolveHashtag(request.getHashtagId()));
                if (request.getPlaceId() != null) {
                        outfit.setPlace(placeRepository.findById(request.getPlaceId()).orElse(null));
                }
                if (request.getBodyTypeId() != null) {
                        outfit.setBodyType(bodyTypeRepository.findById(request.getBodyTypeId()).orElse(null));
                }
                return toDto(trendingOutfitRepository.save(outfit));
        }

        @Override
        @Transactional
        public void delete(Long id) {
                trendingOutfitRepository.delete(findOutfit(id));
        }

        private TrendingOutfit findOutfit(Long id) {
                return trendingOutfitRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("TrendingOutfit not found: " + id));
        }

        private Hashtag resolveHashtag(Long id) {
                if (id == null) return null;
                return hashtagRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Hashtag not found: " + id));
        }

        private TrendingOutfitResponseDto toDto(TrendingOutfit t) {
                return TrendingOutfitResponseDto.builder()
                        .id(t.getId())
                        .outfitName(t.getOutfitName())
                        .outfitImage(t.getOutfitImage())
                        .caption(t.getCaption())
                        .description(t.getDescription())
                        .trendingScore(t.getTrendingScore())
                        .userId(t.getUser() != null ? t.getUser().getId() : null)
                        .username(t.getUser() != null ? t.getUser().getUsername() : null)
                        .placeId(t.getPlace() != null ? t.getPlace().getId() : null)
                        .hashtagId(t.getHashtag() != null ? t.getHashtag().getId() : null)
                        .hashtagName(t.getHashtag() != null ? t.getHashtag().getHashtagName() : null)
                        .bodyTypeId(t.getBodyType() != null ? t.getBodyType().getId() : null)
                        .voteCount(t.getVotes() != null ? t.getVotes().size() : 0)
                        .build();
        }
}