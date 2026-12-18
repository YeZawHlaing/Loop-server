package com.server.loop.service.serviceImpl;

import java.util.List;

import com.server.loop.common.exception.ResourceNotFoundException;
import com.server.loop.dto.requestDto.HashtagTierRequestDto;
import com.server.loop.dto.responseDto.HashtagTierResponseDto;
import com.server.loop.service.HashtagTierService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.server.loop.models.HashtagTier;
import com.server.loop.repositories.HashtagTierRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HashtagTierServiceImpl implements HashtagTierService {

    private final HashtagTierRepository hashtagTierRepository;

    @Override
    @Transactional
    public HashtagTierResponseDto create(HashtagTierRequestDto request) {
        HashtagTier tier = HashtagTier.builder()
                .tierName(request.getTierName())
                .tierNumber(request.getTierNumber())
                .build();
        return toDto(hashtagTierRepository.save(tier));
    }

    @Override
    public HashtagTierResponseDto getById(Long id) {
        return toDto(findTier(id));
    }

    @Override
    public List<HashtagTierResponseDto> getAll() {
        return hashtagTierRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public HashtagTierResponseDto update(Long id, HashtagTierRequestDto request) {
        HashtagTier tier = findTier(id);
        tier.setTierName(request.getTierName());
        tier.setTierNumber(request.getTierNumber());
        return toDto(hashtagTierRepository.save(tier));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        hashtagTierRepository.delete(findTier(id));
    }

    private HashtagTier findTier(Long id) {
        return hashtagTierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("HashtagTier not found: " + id));
    }

    private HashtagTierResponseDto toDto(HashtagTier tier) {
        return HashtagTierResponseDto.builder()
                .id(tier.getId())
                .tierName(tier.getTierName())
                .tierNumber(tier.getTierNumber())
                .hashtagCount(tier.getHashtags() != null ? tier.getHashtags().size() : 0)
                .build();
    }
}