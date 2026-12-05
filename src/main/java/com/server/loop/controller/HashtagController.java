package com.server.loop.controller;

import com.server.loop.dto.requestDto.HashtagPatchRequestDto;
import com.server.loop.dto.requestDto.HashtagRequestDto;
import com.server.loop.dto.responseDto.HashtagResponseDto;
import com.server.loop.service.HashtagService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;


@RestController
@RequestMapping("/api/v1/hashtags")
@RequiredArgsConstructor
@Validated
public class HashtagController {

    private final HashtagService hashtagService;

    @PostMapping
    public ResponseEntity<HashtagResponseDto> create(@Valid @RequestBody HashtagRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hashtagService.create(requestDto));
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<HashtagResponseDto>> bulkCreate(
            @RequestBody @NotEmpty(message = "Hashtag list must not be empty")
            List<@Valid HashtagRequestDto> requestDtos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hashtagService.bulkCreate(requestDtos));
    }

    @GetMapping
    public ResponseEntity<List<HashtagResponseDto>> getAll() {
        return ResponseEntity.ok(hashtagService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HashtagResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(hashtagService.getById(id));
    }

    @GetMapping("/by-tag")
    public ResponseEntity<HashtagResponseDto> getByHashtag(@RequestParam("tag") String tag) {
        return ResponseEntity.ok(hashtagService.getByHashtag(tag));
    }

    @PutMapping("/{id}")
    public ResponseEntity<HashtagResponseDto> updateById(
            @PathVariable Long id,
            @Valid @RequestBody HashtagRequestDto requestDto) {
        return ResponseEntity.ok(hashtagService.updateById(id, requestDto));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<HashtagResponseDto> patchUpdate(
            @PathVariable Long id,
            @Valid @RequestBody HashtagPatchRequestDto patchDto) {
        return ResponseEntity.ok(hashtagService.patchUpdate(id, patchDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> softDelete(@PathVariable Long id) {
        hashtagService.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/hard")
    public ResponseEntity<Void> hardDelete(@PathVariable Long id) {
        hashtagService.hardDelete(id);
        return ResponseEntity.noContent().build();
    }
}