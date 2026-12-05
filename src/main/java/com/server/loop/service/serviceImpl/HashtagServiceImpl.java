package com.server.loop.service.serviceImpl;

import com.server.loop.common.constant.Status;
import com.server.loop.dto.requestDto.HashtagPatchRequestDto;
import com.server.loop.dto.requestDto.HashtagRequestDto;
import com.server.loop.dto.responseDto.HashtagResponseDto;
import com.server.loop.models.Hashtag;
import com.server.loop.models.HashtagTier;
import com.server.loop.repositories.HashtagRepository;
import com.server.loop.repositories.HashtagTierRepository;
import com.server.loop.service.HashtagService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HashtagServiceImpl implements HashtagService {

    private final HashtagRepository hashtagRepository;
    private final HashtagTierRepository hashtagTierRepository;

    @Override
    @Transactional
    public HashtagResponseDto create(HashtagRequestDto requestDto) {
        String normalizedTag = normalizeHashtag(requestDto.getHashtagName());

        if (hashtagRepository.existsByHashtagNameIgnoreCaseAndStatusNot(normalizedTag, Status.INACTIVE)) {
            throw new IllegalArgumentException("Hashtag already exists: " + normalizedTag);
        }

        HashtagTier tier = findActiveTierById(requestDto.getTierId());

        Hashtag entity = Hashtag.builder()
                .hashtagName(normalizedTag)
                .tier(tier)
                .build();

        return toResponseDto(hashtagRepository.save(entity));
    }

    @Override
    @Transactional
    public List<HashtagResponseDto> bulkCreate(List<HashtagRequestDto> requestDtos) {
        if (requestDtos == null || requestDtos.isEmpty()) {
            throw new IllegalArgumentException("Hashtag list must not be empty");
        }

        Set<String> seenInBatch = new HashSet<>();
        List<Hashtag> entitiesToSave = new ArrayList<>();

        for (HashtagRequestDto dto : requestDtos) {
            String normalizedTag = normalizeHashtag(dto.getHashtagName());

            if (!seenInBatch.add(normalizedTag.toLowerCase())) {
                throw new IllegalArgumentException("Duplicate hashtag in bulk request: " + normalizedTag);
            }

            if (hashtagRepository.existsByHashtagNameIgnoreCaseAndStatusNot(normalizedTag, Status.INACTIVE)) {
                throw new IllegalArgumentException("Hashtag already exists: " + normalizedTag);
            }

            HashtagTier tier = findActiveTierById(dto.getTierId());

            entitiesToSave.add(Hashtag.builder()
                    .hashtagName(normalizedTag)
                    .tier(tier)
                    .build());
        }

        return hashtagRepository.saveAll(entitiesToSave)
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    public List<HashtagResponseDto> getAll() {
        return hashtagRepository.findAllByStatusNotOrderByIdAsc(Status.INACTIVE)
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    public HashtagResponseDto getById(Long id) {
        return toResponseDto(findActiveById(id));
    }

    @Override
    public HashtagResponseDto getByHashtag(String hashtagName) {
        String normalizedTag = normalizeHashtag(hashtagName);
        Hashtag entity = hashtagRepository.findByHashtagNameIgnoreCaseAndStatusNot(normalizedTag, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("Hashtag not found: " + normalizedTag));
        return toResponseDto(entity);
    }

    @Override
    @Transactional
    public HashtagResponseDto updateById(Long id, HashtagRequestDto requestDto) {
        Hashtag entity = findActiveById(id);
        String normalizedTag = normalizeHashtag(requestDto.getHashtagName());

        if (hashtagRepository.existsByHashtagNameIgnoreCaseAndIdNotAndStatusNot(
                normalizedTag, id, Status.INACTIVE)) {
            throw new IllegalArgumentException("Hashtag already exists: " + normalizedTag);
        }

        HashtagTier tier = findActiveTierById(requestDto.getTierId());

        entity.setHashtagName(normalizedTag);
        entity.setTier(tier);

        return toResponseDto(hashtagRepository.save(entity));
    }

    @Override
    @Transactional
    public HashtagResponseDto patchUpdate(Long id, HashtagPatchRequestDto patchDto) {
        Hashtag entity = findActiveById(id);

        if (patchDto.getHashtagName() != null) {
            if (patchDto.getHashtagName().isBlank()) {
                throw new IllegalArgumentException("Hashtag name cannot be blank");
            }
            String normalizedTag = normalizeHashtag(patchDto.getHashtagName());
            if (hashtagRepository.existsByHashtagNameIgnoreCaseAndIdNotAndStatusNot(
                    normalizedTag, id, Status.INACTIVE)) {
                throw new IllegalArgumentException("Hashtag already exists: " + normalizedTag);
            }
            entity.setHashtagName(normalizedTag);
        }

        if (patchDto.getTierId() != null) {
            HashtagTier tier = findActiveTierById(patchDto.getTierId());
            entity.setTier(tier);
        }

        return toResponseDto(hashtagRepository.save(entity));
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        Hashtag entity = findActiveById(id);
        entity.delete();
        hashtagRepository.save(entity);
    }

    @Override
    @Transactional
    public void hardDelete(Long id) {
        Hashtag entity = hashtagRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Hashtag not found with id: " + id));
        hashtagRepository.delete(entity);
    }

    private Hashtag findActiveById(Long id) {
        return hashtagRepository.findByIdAndStatusNot(id, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("Hashtag not found with id: " + id));
    }

    private HashtagTier findActiveTierById(Long tierId) {
        return hashtagTierRepository.findByIdAndStatusNot(tierId, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("HashtagTier not found with id: " + tierId));
    }

    private String normalizeHashtag(String rawName) {
        String trimmed = rawName.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Hashtag name cannot be empty");
        }
        return trimmed.startsWith("#") ? trimmed : "#" + trimmed;
    }

    private HashtagResponseDto toResponseDto(Hashtag entity) {
        HashtagTier tier = entity.getTier();
        return HashtagResponseDto.builder()
                .id(entity.getId())
                .hashtagName(entity.getHashtagName())
                .tierId(tier != null ? tier.getId() : null)
                .tierName(tier != null ? tier.getTierName() : null)
                .tierNumber(tier != null ? tier.getTierNumber() : null)
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
