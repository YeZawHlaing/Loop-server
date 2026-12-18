package com.server.loop.service.serviceImpl;

import java.util.List;

import com.server.loop.common.exception.ResourceNotFoundException;
import com.server.loop.dto.requestDto.HashtagRequestDto;
import com.server.loop.dto.responseDto.HashtagResponseDto;
import com.server.loop.service.HashtagService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.server.loop.models.Hashtag;
import com.server.loop.models.HashtagTier;
import com.server.loop.repositories.HashtagRepository;
import com.server.loop.repositories.HashtagTierRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HashtagServiceImpl implements HashtagService {

    private final HashtagRepository hashtagRepository;
    private final HashtagTierRepository hashtagTierRepository;

    @Override
    @Transactional
    public HashtagResponseDto create(HashtagRequestDto request) {
        HashtagTier tier = findTier(request.getTierId());
        String normalized = normalize(request.getHashtagName());

        Hashtag hashtag = Hashtag.builder()
                .hashtagName(normalized)
                .tier(tier)
                .build();
        return toDto(hashtagRepository.save(hashtag));
    }

    @Override
    public HashtagResponseDto getById(Long id) {
        return toDto(findHashtag(id));
    }

    @Override
    public List<HashtagResponseDto> getAll() {
        return hashtagRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<HashtagResponseDto> getByTierId(Long tierId) {
        return hashtagRepository.findAll().stream()
                .map(h -> toDto((Hashtag) h))
                .toList();

    }

    @Override
    @Transactional
    public HashtagResponseDto update(Long id, HashtagRequestDto request) {
        Hashtag hashtag = findHashtag(id);
        hashtag.setHashtagName(normalize(request.getHashtagName()));
        hashtag.setTier(findTier(request.getTierId()));
        return toDto(hashtagRepository.save(hashtag));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        hashtagRepository.delete(findHashtag(id));
    }

    private String normalize(String raw) {
        return raw.trim().toLowerCase().replaceAll("^#+", "");
    }

    private Hashtag findHashtag(Long id) {
        return hashtagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hashtag not found: " + id));
    }

    private HashtagTier findTier(Long id) {
        return hashtagTierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("HashtagTier not found: " + id));
    }

    public static HashtagResponseDto toDtoStatic(Hashtag h) {
        return HashtagResponseDto.builder()
                .id(h.getId())
                .hashtagName(h.getHashtagName())
                .tierId(h.getTier().getId())
                .tierName(h.getTier().getTierName())
                .tierNumber(h.getTier().getTierNumber())
                .build();
    }

    private HashtagResponseDto toDto(Hashtag h) {
        return toDtoStatic(h);
    }
}