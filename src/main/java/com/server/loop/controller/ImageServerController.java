package com.server.loop.controller;


import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.server.loop.dto.requestDto.ImageServerRequestDto;
import com.server.loop.dto.responseDto.ImageServerResponseDto;
import com.server.loop.service.ImageServerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/images")
@RequiredArgsConstructor
public class ImageServerController {

    private final ImageServerService imageServerService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImageServerResponseDto> upload(
            @RequestPart("files") List<MultipartFile> files,
            @RequestPart(value = "meta", required = false) ImageServerRequestDto meta) {
        return ResponseEntity.status(HttpStatus.CREATED).body(imageServerService.upload(files, meta));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ImageServerResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(imageServerService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<ImageServerResponseDto>> getAll() {
        return ResponseEntity.ok(imageServerService.getAll());
    }

    @PostMapping(value = "/{id}/append", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImageServerResponseDto> appendImages(
            @PathVariable Long id,
            @RequestPart("files") List<MultipartFile> files,
            @RequestParam(value = "folder", required = false) String folder) {
        return ResponseEntity.ok(imageServerService.appendImages(id, files, folder));
    }

    @DeleteMapping("/{id}/url")
    public ResponseEntity<ImageServerResponseDto> deleteImageUrl(
            @PathVariable Long id,
            @RequestParam String imageUrl) {
        return ResponseEntity.ok(imageServerService.deleteImageUrl(id, imageUrl));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        imageServerService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
