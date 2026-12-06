package com.server.loop.controller;

import com.server.loop.dto.requestDto.HashtagTierRequestDto;
import com.server.loop.dto.responseDto.HashtagTierResponseDto;
import com.server.loop.service.HashtagTierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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


import java.util.List;

@RestController
@RequestMapping("/api/v1/hashtag-tiers")
@RequiredArgsConstructor
public class HashtagTierController {

    private final HashtagTierService hashtagTierService;

    @PostMapping
    public ResponseEntity<HashtagTierResponseDto> create(@Valid @RequestBody HashtagTierRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hashtagTierService.create(requestDto));
    }

    @GetMapping
    public ResponseEntity<List<HashtagTierResponseDto>> getAll() {
        return ResponseEntity.ok(hashtagTierService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HashtagTierResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(hashtagTierService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<HashtagTierResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody HashtagTierRequestDto requestDto) {
        return ResponseEntity.ok(hashtagTierService.update(id, requestDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        hashtagTierService.delete(id);
        return ResponseEntity.noContent().build();
    }
}