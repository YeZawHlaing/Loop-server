package com.server.loop.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.server.loop.dto.requestDto.HashtagTierRequestDto;
import com.server.loop.dto.responseDto.HashtagTierResponseDto;
import com.server.loop.service.HashtagTierService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/hashtag-tiers")
@RequiredArgsConstructor
public class HashtagTierController {

    private final HashtagTierService hashtagTierService;

    @PostMapping
    public ResponseEntity<HashtagTierResponseDto> create(
            @Valid @RequestBody HashtagTierRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hashtagTierService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HashtagTierResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(hashtagTierService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<HashtagTierResponseDto>> getAll() {
        return ResponseEntity.ok(hashtagTierService.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<HashtagTierResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody HashtagTierRequestDto request) {
        return ResponseEntity.ok(hashtagTierService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        hashtagTierService.delete(id);
        return ResponseEntity.noContent().build();
    }
}