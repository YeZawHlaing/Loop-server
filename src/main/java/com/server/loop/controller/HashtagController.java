package com.server.loop.controller;


import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.server.loop.dto.requestDto.HashtagRequestDto;
import com.server.loop.dto.responseDto.HashtagResponseDto;
import com.server.loop.service.HashtagService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/hashtags")
@RequiredArgsConstructor
public class HashtagController {

    private final HashtagService hashtagService;

    @PostMapping
    public ResponseEntity<HashtagResponseDto> create(
            @Valid @RequestBody HashtagRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hashtagService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HashtagResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(hashtagService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<HashtagResponseDto>> getAll() {
        return ResponseEntity.ok(hashtagService.getAll());
    }

    @GetMapping("/tier/{tierId}")
    public ResponseEntity<List<HashtagResponseDto>> getByTierId(@PathVariable Long tierId) {
        return ResponseEntity.ok(hashtagService.getByTierId(tierId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<HashtagResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody HashtagRequestDto request) {
        return ResponseEntity.ok(hashtagService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        hashtagService.delete(id);
        return ResponseEntity.noContent().build();
    }
}