package com.server.loop.service.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.server.loop.common.constant.Status;
import com.server.loop.dto.requestDto.PlaceRequestDto;
import com.server.loop.dto.responseDto.PlaceResponseDto;
import com.server.loop.models.Hashtag;
import com.server.loop.models.Place;
import com.server.loop.repositories.HashtagRepository;
import com.server.loop.repositories.PlaceRepository;
import com.server.loop.service.PlaceService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional

public class PlaceServiceImpl implements PlaceService {

    private final PlaceRepository placeRepository;
    private final HashtagRepository hashtagRepository;

    // Create Place
    @Override
    public PlaceResponseDto createPlace(PlaceRequestDto requestDto) {

        // Check duplicate place name
        if (placeRepository.existsByPlaceNameIgnoreCaseAndStatusNot(
                requestDto.getPlaceName(), Status.INACTIVE)) {
            throw new EntityNotFoundException("Place name already exists");
        }

        // Find Hashtag
        Hashtag hashtag = hashtagRepository
                .findByIdAndStatusNot(requestDto.getHashtagId(), Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("Hashtag not found"));

        // Create Place entity
        Place place = new Place();
        place.setPlaceName(requestDto.getPlaceName());
        place.setPlaceImage(requestDto.getPlaceImage());
        place.setHashtag(hashtag);
        place.setStatus(Status.ACTIVE);

        Place savedPlace = placeRepository.save(place);

        return mapToResponseDto(savedPlace);
    }

    // Get All Places
    @Override
    @Transactional(readOnly = true)
    public List<PlaceResponseDto> getAllPlaces() {

        return placeRepository
                .findAllByStatusNotOrderByIdAsc(Status.INACTIVE)
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    // Get Place By ID
    @Override
    @Transactional(readOnly = true)
    public PlaceResponseDto getPlaceById(Long id) {

        Place place = placeRepository
                .findByIdAndStatusNot(id, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("Place not found"));

        return mapToResponseDto(place);
    }

    // Update Place
    @Override
    public PlaceResponseDto updatePlace(Long id, PlaceRequestDto requestDto) {

        Place place = placeRepository
                .findByIdAndStatusNot(id, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("Place not found"));

        // Check duplicate name excluding current Place
        if (placeRepository.existsByPlaceNameIgnoreCaseAndIdNotAndStatusNot(
                requestDto.getPlaceName(), id, Status.INACTIVE)) {
            throw new EntityNotFoundException("Place name already exists");
        }

        // Find Hashtag
        Hashtag hashtag = hashtagRepository
                .findByIdAndStatusNot(requestDto.getHashtagId(), Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("Hashtag not found"));

        place.setPlaceName(requestDto.getPlaceName());
        place.setPlaceImage(requestDto.getPlaceImage());
        place.setHashtag(hashtag);

        Place updatedPlace = placeRepository.save(place);

        return mapToResponseDto(updatedPlace);
    }

    // Soft Delete Place
    @Override
    public void deletePlace(Long id) {

        Place place = placeRepository
                .findByIdAndStatusNot(id, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("Place not found"));

        place.setStatus(Status.INACTIVE);

        placeRepository.save(place);
    }

    // Convert Entity to Response DTO
    private PlaceResponseDto mapToResponseDto(Place place) {

        return PlaceResponseDto.builder()
                .id(place.getId())
                .placeName(place.getPlaceName())
                .placeImage(place.getPlaceImage())
                .hashtagId(place.getHashtag().getId())
                .hashtagName(place.getHashtag().getHashtagName())
                .build();
    }
}
