package com.server.loop.service.serviceImpl;


import com.server.loop.common.constant.Status;
import com.server.loop.dto.requestDto.HashtagTierRequestDto;
import com.server.loop.dto.responseDto.HashtagTierResponseDto;
import com.server.loop.models.HashtagTier;
import com.server.loop.repositories.HashtagTierRepository;
import com.server.loop.service.HashtagTierService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HashtagTierServiceImpl implements HashtagTierService {

    private final HashtagTierRepository hashtagTierRepository;

    @Override
    @Transactional
    public HashtagTierResponseDto create(HashtagTierRequestDto requestDto) {
        if (hashtagTierRepository.existsByTierNumberAndStatusNot(requestDto.getTierNumber(), Status.INACTIVE)) {
            throw new IllegalArgumentException("Hashtag tier number already exists: " + requestDto.getTierNumber());
        }

        HashtagTier entity = HashtagTier.builder()
                .tierName(requestDto.getTierName().trim())
                .tierNumber(requestDto.getTierNumber())
                .build();

        HashtagTier saved = hashtagTierRepository.save(entity);
        return toResponseDto(saved);
    }

    @Override
    public List<HashtagTierResponseDto> getAll() {
        return hashtagTierRepository.findAllByStatusNotOrderByTierNumberAsc(Status.INACTIVE)
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    public HashtagTierResponseDto getById(Long id) {
        HashtagTier entity = findActiveById(id);
        return toResponseDto(entity);
    }

    @Override
    @Transactional
    public HashtagTierResponseDto update(Long id, HashtagTierRequestDto requestDto) {
        HashtagTier entity = findActiveById(id);

        if (hashtagTierRepository.existsByTierNumberAndIdNotAndStatusNot(
                requestDto.getTierNumber(), id, Status.INACTIVE)) {
            throw new IllegalArgumentException("Hashtag tier number already exists: " + requestDto.getTierNumber());
        }

        entity.setTierName(requestDto.getTierName().trim());
        entity.setTierNumber(requestDto.getTierNumber());

        HashtagTier updated = hashtagTierRepository.save(entity);
        return toResponseDto(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        HashtagTier entity = findActiveById(id);
        entity.delete();
        hashtagTierRepository.save(entity);
    }

    private HashtagTier findActiveById(Long id) {
        return hashtagTierRepository.findByIdAndStatusNot(id, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("HashtagTier not found with id: " + id));
    }

    private HashtagTierResponseDto toResponseDto(HashtagTier entity) {
        return HashtagTierResponseDto.builder()
                .id(entity.getId())
                .tierName(entity.getTierName())
                .tierNumber(entity.getTierNumber())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}