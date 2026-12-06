package com.server.loop.service.serviceImpl;

import com.server.loop.models.User;

import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.server.loop.common.constant.Status;
import com.server.loop.dto.requestDto.UserBodyMetricsRequestDto;
import com.server.loop.dto.responseDto.UserBodyMetricsResponseDto;
import com.server.loop.models.BodyType;
import com.server.loop.models.Hashtag;
import com.server.loop.models.UserBodyMetrics;
import com.server.loop.repositories.BodyTypeRepository;
import com.server.loop.repositories.HashtagRepository;
import com.server.loop.repositories.UserBodyMetricsRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.UserBodyMetricsService;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserBodyMetricsServiceImpl implements UserBodyMetricsService {

    private final UserBodyMetricsRepository userBodyMetricsRepository;
    private final UserRepository userRepository;
    private final BodyTypeRepository bodyTypeRepository;
    private final HashtagRepository hashTagRepository;
    private final ModelMapper modelMapper;

    // Create User Body Metrics

    @Override
    public UserBodyMetricsResponseDto createUserBodyMetrics(
            UserBodyMetricsRequestDto requestDto) {

        // Find User
        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found with ID: " + requestDto.getUserId()));

        // Check User Status
        if (user.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "User not found with ID: " + requestDto.getUserId());
        }

        // Find existing Metrics for the User
        UserBodyMetrics metrics = userBodyMetricsRepository
                .findByUserId(requestDto.getUserId())
                .orElse(null);

        // Check existing active Metrics
        if (metrics != null && metrics.getStatus() == Status.ACTIVE) {
            throw new EntityExistsException(
                    "This user already has body metrics.");
        }

        // Create new Object if no existing record
        if (metrics == null) {
            metrics = new UserBodyMetrics();
        }

        // Set Metrics Data
        metrics.setHeight(requestDto.getHeight());
        metrics.setWeight(requestDto.getWeight());
        metrics.setShoulderWidth(requestDto.getShoulderWidth());
        metrics.setFootSize(requestDto.getFootSize());
        metrics.setSkinTone(requestDto.getSkinTone());
        metrics.setUnderTone(requestDto.getUnderTone());
        metrics.setSkinType(requestDto.getSkinType());

        // Set User
        metrics.setUser(user);

        // Find BodyType by ID
        if (requestDto.getBodyTypeId() != null) {

            BodyType bodyType = bodyTypeRepository
                    .findById(requestDto.getBodyTypeId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Body Type not found with ID: "
                                    + requestDto.getBodyTypeId()));

            metrics.setBodyType(bodyType);

        } else {
            metrics.setBodyType(null);
        }

        // Find Hashtag by ID
        if (requestDto.getHashtagId() != null) {

            Hashtag hashtag = hashTagRepository
                    .findById(requestDto.getHashtagId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Hashtag not found with ID: "
                                    + requestDto.getHashtagId()));

            metrics.setHashtag(hashtag);

        } else {
            metrics.setHashtag(null);
        }

        // Reactivate previously deleted Metrics
        metrics.setStatus(Status.ACTIVE);
        metrics.setDeletedAt(null);

        // Save Metrics
        UserBodyMetrics savedMetrics = userBodyMetricsRepository.save(metrics);

        // Return Response DTO
        return mapToResponseDto(savedMetrics);
    }

    // Get User Body Metrics by ID
    @Override
    public UserBodyMetricsResponseDto getUserBodyMetricsById(Long id) {

        UserBodyMetrics metrics = userBodyMetricsRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User Body Metrics not found with ID: " + id));

        if (metrics.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "User Body Metrics not found with ID: " + id);
        }

        return mapToResponseDto(metrics);
    }

    // Get User Body Metrics by User ID
    @Override
    public UserBodyMetricsResponseDto getUserBodyMetricsByUserId(Long userId) {

        UserBodyMetrics metrics = userBodyMetricsRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User Body Metrics not found for User ID: " + userId));

        if (metrics.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "User Body Metrics not found for User ID: " + userId);
        }

        return mapToResponseDto(metrics);
    }

    // Get All User Body Metrics
    @Override
    public List<UserBodyMetricsResponseDto> getAllUserBodyMetrics() {

        List<UserBodyMetrics> metricsList = userBodyMetricsRepository.findAll();

        return metricsList.stream()
                .filter(metrics -> metrics.getStatus() == Status.ACTIVE)
                .map(this::mapToResponseDto)
                .toList();
    }

    // Update User Body Metrics by ID
    @Override
    public UserBodyMetricsResponseDto updateUserBodyMetrics(
            Long id,
            UserBodyMetricsRequestDto requestDto) {

        // Find existing Metrics
        UserBodyMetrics metrics = userBodyMetricsRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User Body Metrics not found with ID: " + id));

        // Check Status
        if (metrics.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "User Body Metrics not found with ID: " + id);
        }

        // Update Metrics Data
        metrics.setHeight(requestDto.getHeight());
        metrics.setWeight(requestDto.getWeight());
        metrics.setShoulderWidth(requestDto.getShoulderWidth());
        metrics.setFootSize(requestDto.getFootSize());
        metrics.setSkinTone(requestDto.getSkinTone());
        metrics.setUnderTone(requestDto.getUnderTone());
        metrics.setSkinType(requestDto.getSkinType());

        // Find and Update BodyType
        if (requestDto.getBodyTypeId() != null) {
            BodyType bodyType = bodyTypeRepository.findById(requestDto.getBodyTypeId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Body Type not found with ID: " + requestDto.getBodyTypeId()));

            metrics.setBodyType(bodyType);
        } else {
            metrics.setBodyType(null);
        }

        // Find and Update Hashtag
        if (requestDto.getHashtagId() != null) {
            Hashtag hashtag = hashTagRepository.findById(requestDto.getHashtagId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Hashtag not found with ID: " + requestDto.getHashtagId()));

            metrics.setHashtag(hashtag);
        } else {
            metrics.setHashtag(null);
        }

        // Save Updated Metrics
        UserBodyMetrics updatedMetrics = userBodyMetricsRepository.save(metrics);

        return mapToResponseDto(updatedMetrics);
    }

    // Delete User Body Metrics by ID
    @Override
    public void deleteUserBodyMetrics(Long id) {

        UserBodyMetrics metrics = userBodyMetricsRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User Body Metrics not found with ID: " + id));

        if (metrics.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "User Body Metrics not found with ID: " + id);
        }

        metrics.setStatus(Status.INACTIVE);
        metrics.setDeletedAt(LocalDateTime.now());

        userBodyMetricsRepository.save(metrics);
    }

    // Convert Entity to Response DTO
    private UserBodyMetricsResponseDto mapToResponseDto(
            UserBodyMetrics metrics) {

        UserBodyMetricsResponseDto responseDto = modelMapper.map(metrics, UserBodyMetricsResponseDto.class);

        responseDto.setUserId(
                metrics.getUser() != null
                        ? metrics.getUser().getId()
                        : null);

        responseDto.setBodyTypeId(
                metrics.getBodyType() != null
                        ? metrics.getBodyType().getId()
                        : null);

        responseDto.setHashtagId(
                metrics.getHashtag() != null
                        ? metrics.getHashtag().getId()
                        : null);

        return responseDto;
    }
}
