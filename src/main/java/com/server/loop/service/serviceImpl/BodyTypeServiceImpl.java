package com.server.loop.service.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.server.loop.common.constant.Status;
import com.server.loop.dto.requestDto.BodyTypeRequestDto;
import com.server.loop.dto.responseDto.BodyTypeResponseDto;
import com.server.loop.models.BodyType;
import com.server.loop.models.Hashtag;
import com.server.loop.repositories.BodyTypeRepository;
import com.server.loop.repositories.HashtagRepository;
import com.server.loop.service.BodyTypeService;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional

public class BodyTypeServiceImpl implements BodyTypeService {
    private final BodyTypeRepository bodyTypeRepository;
    private final HashtagRepository hashtagRepository;
    private final ModelMapper modelMapper;

    // Create Body Type
    @Override
    public BodyTypeResponseDto createBodyType(BodyTypeRequestDto requestDto) {

        // Check duplicate Body Type Name
        BodyType existingBodyType = bodyTypeRepository
                .findByBodyTypeName(requestDto.getBodyTypeName())
                .orElse(null);

        BodyType bodyType;

        if (existingBodyType != null) {

            if (existingBodyType.getStatus() == Status.ACTIVE) {
                throw new EntityExistsException(
                        "Body Type already exists: " + requestDto.getBodyTypeName());
            }

            // Reactivate inactive Body Type
            bodyType = existingBodyType;
            bodyType.setStatus(Status.ACTIVE);
            bodyType.setDeletedAt(null);

        } else {
            bodyType = new BodyType();
        }

        // Set Body Type Name
        bodyType.setBodyTypeName(requestDto.getBodyTypeName());

        // Find Hashtag (Optional)
        if (requestDto.getHashtagId() != null) {

            Hashtag hashtag = hashtagRepository.findById(requestDto.getHashtagId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Hashtag not found with ID: " + requestDto.getHashtagId()));

            bodyType.setHashtag(hashtag);

        } else {
            bodyType.setHashtag(null);
        }

        // Save Body Type
        BodyType savedBodyType = bodyTypeRepository.save(bodyType);

        return mapToResponseDto(savedBodyType);
    }

    // Get Body Type By ID
    @Override
    @Transactional(readOnly = true)
    public BodyTypeResponseDto getBodyTypeById(Long id) {

        BodyType bodyType = bodyTypeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Body Type not found with ID: " + id));

        if (bodyType.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "Body Type not found with ID: " + id);
        }

        return mapToResponseDto(bodyType);
    }

    // Get Body Type By Name
    @Override
    @Transactional(readOnly = true)
    public BodyTypeResponseDto getBodyTypeByName(String bodyTypeName) {

        BodyType bodyType = bodyTypeRepository.findByBodyTypeName(bodyTypeName)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Body Type not found: " + bodyTypeName));

        if (bodyType.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "Body Type not found: " + bodyTypeName);
        }

        return mapToResponseDto(bodyType);
    }

    // Get All Active Body Types
    @Override
    @Transactional(readOnly = true)
    public List<BodyTypeResponseDto> getAllBodyTypes() {

        List<BodyType> bodyTypes = bodyTypeRepository.findAll();

        return bodyTypes.stream()
                .filter(bodyType -> bodyType.getStatus() == Status.ACTIVE)
                .map(this::mapToResponseDto)
                .toList();
    }

    // Update Body Type
    @Override
    public BodyTypeResponseDto updateBodyType(
            Long id, BodyTypeRequestDto requestDto) {

        // Find existing Body Type
        BodyType bodyType = bodyTypeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Body Type not found with ID: " + id));

        // Check Status
        if (bodyType.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "Body Type not found with ID: " + id);
        }

        // Check duplicate Body Type Name
        BodyType existingBodyType = bodyTypeRepository
                .findByBodyTypeName(requestDto.getBodyTypeName())
                .orElse(null);

        if (existingBodyType != null
                && !existingBodyType.getId().equals(id)) {

            throw new EntityExistsException(
                    "Body Type already exists: " + requestDto.getBodyTypeName());
        }

        // Update Body Type Name
        bodyType.setBodyTypeName(requestDto.getBodyTypeName());

        // Find Hashtag (Optional)
        if (requestDto.getHashtagId() != null) {

            Hashtag hashtag = hashtagRepository.findById(requestDto.getHashtagId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Hashtag not found with ID: " + requestDto.getHashtagId()));

            bodyType.setHashtag(hashtag);

        } else {
            bodyType.setHashtag(null);
        }

        // Save Updated Body Type
        BodyType updatedBodyType = bodyTypeRepository.save(bodyType);

        return mapToResponseDto(updatedBodyType);
    }

    // Delete Body Type (Soft Delete)
    @Override
    public void deleteBodyType(Long id) {

        BodyType bodyType = bodyTypeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Body Type not found with ID: " + id));

        if (bodyType.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "Body Type not found with ID: " + id);
        }

        bodyType.setStatus(Status.INACTIVE);
        bodyType.setDeletedAt(LocalDateTime.now());

        bodyTypeRepository.save(bodyType);
    }

    // Convert Entity to Response DTO
    private BodyTypeResponseDto mapToResponseDto(BodyType bodyType) {

        BodyTypeResponseDto responseDto = modelMapper.map(
                bodyType, BodyTypeResponseDto.class);

        responseDto.setHashtagId(
                bodyType.getHashtag() != null
                        ? bodyType.getHashtag().getId()
                        : null);

        return responseDto;
    }
}
