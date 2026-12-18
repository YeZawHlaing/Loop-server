package com.server.loop.controller;


import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.server.loop.dto.requestDto.PageRequestDto;
import com.server.loop.dto.responseDto.PageResponseDto;
import com.server.loop.service.PageService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/pages")
@RequiredArgsConstructor
public class PageController {

    private final PageService pageService;

    @PostMapping(value = "/owner/{ownerId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PageResponseDto> create(
            @PathVariable Long ownerId,
            @Valid @RequestPart("request") PageRequestDto request,
            @RequestPart(value = "file", required = false) MultipartFile pageImageFile) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pageService.create(ownerId, request, pageImageFile));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PageResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(pageService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<PageResponseDto>> getAll() {
        return ResponseEntity.ok(pageService.getAll());
    }

    // Triggered when user clicks the arrow on a post -> shops matching the post's hashtags
    @GetMapping("/match/post/{postId}")
    public ResponseEntity<List<PageResponseDto>> getShopsByPostHashtags(@PathVariable Long postId) {
        return ResponseEntity.ok(pageService.getShopsByPostHashtags(postId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PageResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody PageRequestDto request) {
        return ResponseEntity.ok(pageService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pageService.delete(id);
        return ResponseEntity.noContent().build();
    }
}