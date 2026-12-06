package com.server.loop.service.serviceImpl;


import com.server.loop.common.constant.Status;
import com.server.loop.dto.requestDto.ClosetItemsRequestDto;
import com.server.loop.dto.responseDto.ClosetItemsResponseDto;
import com.server.loop.models.ClosetItems;
import com.server.loop.models.Hashtag;
import com.server.loop.models.TrendingOutfit;
import com.server.loop.models.User;
import com.server.loop.repositories.ClosetItemRepository;
import com.server.loop.repositories.HashtagRepository;
import com.server.loop.repositories.TrendingOutfitRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.ClosetItemsService;
import com.server.loop.service.R2StorageService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ClosetItemsServiceImpl implements ClosetItemsService {

    private final ClosetItemRepository closetItemRepository;
    private final UserRepository userRepository;
    private final HashtagRepository hashtagRepository;
    private final TrendingOutfitRepository trendingOutfitRepository;
    private final R2StorageService r2StorageService;
    private final ModelMapper modelMapper;

    @Override
    public ClosetItemsResponseDto createClosetItem(ClosetItemsRequestDto requestDto, MultipartFile imageFile) {
        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found with ID: " + requestDto.getUserId()));

        if (user.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "User not found with ID: " + requestDto.getUserId());
        }

        String uploadedImageUrl = r2StorageService.uploadImage(imageFile, "closet-items");

        ClosetItems closetItem = new ClosetItems();
        closetItem.setClosetImage(uploadedImageUrl);
        closetItem.setColor(requestDto.getColor());
        closetItem.setQuantity(requestDto.getQuantity());
        closetItem.setUser(user);

        if (requestDto.getHashtagId() != null) {
            Hashtag hashtag = hashtagRepository.findById(requestDto.getHashtagId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Hashtag not found with ID: " + requestDto.getHashtagId()));
            closetItem.setHashtag(hashtag);
        } else {
            closetItem.setHashtag(null);
        }

        if (requestDto.getTrendingOutfitId() != null) {
            TrendingOutfit trendingOutfit = trendingOutfitRepository
                    .findById(requestDto.getTrendingOutfitId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Trending Outfit not found with ID: " + requestDto.getTrendingOutfitId()));
            closetItem.setTrendingOutfit(trendingOutfit);
        } else {
            closetItem.setTrendingOutfit(null);
        }

        ClosetItems savedClosetItem = closetItemRepository.save(closetItem);
        return mapToResponseDto(savedClosetItem);
    }

    @Override
    @Transactional(readOnly = true)
    public ClosetItemsResponseDto getClosetItemById(Long id) {
        ClosetItems closetItem = closetItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Closet Item not found with ID: " + id));

        if (closetItem.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "Closet Item not found with ID: " + id);
        }

        return mapToResponseDto(closetItem);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClosetItemsResponseDto> getAllClosetItems() {
        return closetItemRepository.findAll().stream()
                .filter(item -> item.getStatus() == Status.ACTIVE)
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClosetItemsResponseDto> getClosetItemsByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found with ID: " + userId));

        if (user.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "User not found with ID: " + userId);
        }

        return closetItemRepository.findByUser_Id(userId).stream()
                .filter(item -> item.getStatus() == Status.ACTIVE)
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    public ClosetItemsResponseDto updateClosetItem(
            Long id, ClosetItemsRequestDto requestDto, MultipartFile imageFile) {

        ClosetItems closetItem = closetItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Closet Item not found with ID: " + id));

        if (closetItem.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "Closet Item not found with ID: " + id);
        }

        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found with ID: " + requestDto.getUserId()));

        if (user.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "User not found with ID: " + requestDto.getUserId());
        }

        if (imageFile != null && !imageFile.isEmpty()) {
            String oldImageUrl = closetItem.getClosetImage();
            String newImageUrl = r2StorageService.uploadImage(imageFile, "closet-items");
            closetItem.setClosetImage(newImageUrl);
            r2StorageService.deleteByUrl(oldImageUrl);
        } else if (requestDto.getClosetImage() != null && !requestDto.getClosetImage().isBlank()) {
            closetItem.setClosetImage(requestDto.getClosetImage());
        }

        closetItem.setColor(requestDto.getColor());
        closetItem.setQuantity(requestDto.getQuantity());
        closetItem.setUser(user);

        if (requestDto.getHashtagId() != null) {
            Hashtag hashtag = hashtagRepository.findById(requestDto.getHashtagId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Hashtag not found with ID: " + requestDto.getHashtagId()));
            closetItem.setHashtag(hashtag);
        } else {
            closetItem.setHashtag(null);
        }

        if (requestDto.getTrendingOutfitId() != null) {
            TrendingOutfit trendingOutfit = trendingOutfitRepository
                    .findById(requestDto.getTrendingOutfitId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Trending Outfit not found with ID: " + requestDto.getTrendingOutfitId()));
            closetItem.setTrendingOutfit(trendingOutfit);
        } else {
            closetItem.setTrendingOutfit(null);
        }

        ClosetItems updatedClosetItem = closetItemRepository.save(closetItem);
        return mapToResponseDto(updatedClosetItem);
    }

    @Override
    public void deleteClosetItem(Long id) {
        ClosetItems closetItem = closetItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Closet Item not found with ID: " + id));

        if (closetItem.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "Closet Item not found with ID: " + id);
        }

        closetItem.setStatus(Status.INACTIVE);
        closetItem.setDeletedAt(LocalDateTime.now());

        closetItemRepository.save(closetItem);
    }

    private ClosetItemsResponseDto mapToResponseDto(ClosetItems closetItem) {
        ClosetItemsResponseDto responseDto = modelMapper.map(
                closetItem, ClosetItemsResponseDto.class);

        responseDto.setUserId(
                closetItem.getUser() != null ? closetItem.getUser().getId() : null);

        responseDto.setHashtagId(
                closetItem.getHashtag() != null ? closetItem.getHashtag().getId() : null);

        responseDto.setTrendingOutfitId(
                closetItem.getTrendingOutfit() != null ? closetItem.getTrendingOutfit().getId() : null);

        return responseDto;
    }
}