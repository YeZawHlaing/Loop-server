package com.server.loop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.server.loop.dto.requestDto.PlaceRequestDto;
import com.server.loop.dto.responseDto.PlaceResponseDto;
import com.server.loop.service.PlaceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/places")
@RequiredArgsConstructor

public class PlaceController {

    private final PlaceService placeService;

    // Create Place
    @PostMapping
    public ResponseEntity<PlaceResponseDto> createPlace(
            @Valid @RequestBody PlaceRequestDto requestDto) {

        PlaceResponseDto response = placeService.createPlace(requestDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get All Places
    @GetMapping
    public ResponseEntity<List<PlaceResponseDto>> getAllPlaces() {

        return ResponseEntity.ok(placeService.getAllPlaces());
    }

    // Get Place By ID
    @GetMapping("/{id}")
    public ResponseEntity<PlaceResponseDto> getPlaceById(
            @PathVariable Long id) {

        return ResponseEntity.ok(placeService.getPlaceById(id));
    }

    // Update Place
    @PutMapping("/{id}")
    public ResponseEntity<PlaceResponseDto> updatePlace(
            @PathVariable Long id,
            @Valid @RequestBody PlaceRequestDto requestDto) {

        return ResponseEntity.ok(placeService.updatePlace(id, requestDto));
    }

    // Delete Place
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlace(
            @PathVariable Long id) {

        placeService.deletePlace(id);

        return ResponseEntity.noContent().build();
    }
}
