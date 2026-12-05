package com.server.loop.service.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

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

import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ClosetItemsServiceImpl implements ClosetItemsService {

    private final ClosetItemRepository closetItemRepository;
    private final UserRepository userRepository;
    private final HashtagRepository hashtagRepository;
    private final TrendingOutfitRepository trendingOutfitRepository;
    private final ModelMapper modelMapper;

    // Create Closet Item
    public ClosetItemsResponseDto createClosetItem(ClosetItemsRequestDto requestDto) {

        // Find User
        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found with ID" + requestDto.getUserId()));

        if (user.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "User not found with ID:" + requestDto.getUserId());

        }

        // Create Closet Item
        ClosetItems closetItem = new ClosetItems();

        closetItem.setClosetImage(requestDto.getClosetImage());
        closetItem.setColor(requestDto.getColor());
        closetItem.setQuantity(requestDto.getQuantity());
        closetItem.setUser(user);

        // Find Hashtag (Optional)
        if (requestDto.getHashtagId() != null) {
            Hashtag hashtag = hashtagRepository.findById(requestDto.getHashtagId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Hashtag not found with ID:" + requestDto.getHashtagId()));

            closetItem.setHashtag(hashtag);
        } else {
            closetItem.setHashtag(null);
        }

        // Find Trending Outfit (Optional)
        if (requestDto.getTrendingOutfitId() != null) {

            TrendingOutfit trendingOutfit = trendingOutfitRepository
                    .findById(requestDto.getTrendingOutfitId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Trending Outfit not found with ID: "
                                    + requestDto.getTrendingOutfitId()));

            closetItem.setTrendingOutfit(trendingOutfit);

        } else {
            closetItem.setTrendingOutfit(null);
        }
        // Save Closet Item
        ClosetItems savedClosetItem = closetItemRepository.save(closetItem);

        // Return Response DTO
        return mapToResponseDto(savedClosetItem);

    }

    // Get closet Item by ID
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

    // Get All Active Closet Items
    @Override
    @Transactional(readOnly = true)
    public List<ClosetItemsResponseDto> getAllClosetItems() {

        List<ClosetItems> closetItems = closetItemRepository.findAll();

        return closetItems.stream()
                .filter(item -> item.getStatus() == Status.ACTIVE)
                .map(this::mapToResponseDto)
                .toList();
    }

    // Get Closet Items By User ID
    @Override
    @Transactional(readOnly = true)
    public List<ClosetItemsResponseDto> getClosetItemsByUserId(Long userId) {

        // Check User
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found with ID: " + userId));

        if (user.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "User not found with ID: " + userId);
        }

        // Find Closet Items By User ID
        List<ClosetItems> closetItems = closetItemRepository.findByUser_Id(userId);

        return closetItems.stream()
                .filter(item -> item.getStatus() == Status.ACTIVE)
                .map(this::mapToResponseDto)
                .toList();
    }

    // Update Closet Item
    @Override
    public ClosetItemsResponseDto updateClosetItem(
            Long id, ClosetItemsRequestDto requestDto) {

        // Find Existing Closet Item
        ClosetItems closetItem = closetItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Closet Item not found with ID: " + id));

        // Check Status
        if (closetItem.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "Closet Item not found with ID: " + id);
        }

        // Find User
        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found with ID: " + requestDto.getUserId()));

        if (user.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "User not found with ID: " + requestDto.getUserId());
        }

        // Update Closet Item Fields
        closetItem.setClosetImage(requestDto.getClosetImage());
        closetItem.setColor(requestDto.getColor());
        closetItem.setQuantity(requestDto.getQuantity());
        closetItem.setUser(user);

        // Find Hashtag (Optional)
        if (requestDto.getHashtagId() != null) {

            Hashtag hashtag = hashtagRepository.findById(requestDto.getHashtagId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Hashtag not found with ID: " + requestDto.getHashtagId()));

            closetItem.setHashtag(hashtag);

        } else {
            closetItem.setHashtag(null);
        }

        // Find Trending Outfit (Optional)
        if (requestDto.getTrendingOutfitId() != null) {

            TrendingOutfit trendingOutfit = trendingOutfitRepository
                    .findById(requestDto.getTrendingOutfitId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Trending Outfit not found with ID: "
                                    + requestDto.getTrendingOutfitId()));

            closetItem.setTrendingOutfit(trendingOutfit);

        } else {
            closetItem.setTrendingOutfit(null);
        }

        // Save Updated Closet Item
        ClosetItems updatedClosetItem = closetItemRepository.save(closetItem);

        return mapToResponseDto(updatedClosetItem);
    }

    // Delete Closet Item (Soft Delete)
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

    // Convert Entity to Response DTO
    private ClosetItemsResponseDto mapToResponseDto(ClosetItems closetItem) {

        ClosetItemsResponseDto responseDto = modelMapper.map(
                closetItem, ClosetItemsResponseDto.class);

        responseDto.setUserId(
                closetItem.getUser() != null
                        ? closetItem.getUser().getId()
                        : null);

        responseDto.setHashtagId(
                closetItem.getHashtag() != null
                        ? closetItem.getHashtag().getId()
                        : null);

        responseDto.setTrendingOutfitId(
                closetItem.getTrendingOutfit() != null
                        ? closetItem.getTrendingOutfit().getId()
                        : null);

        return responseDto;
    }
}
