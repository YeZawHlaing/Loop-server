package com.server.loop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.server.loop.dto.requestDto.ClosetItemsRequestDto;
import com.server.loop.dto.responseDto.ClosetItemsResponseDto;
import com.server.loop.service.ClosetItemsService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/closet-items")
public class ClosetItemsController {

    private final ClosetItemsService closetItemsService;

    // Create Closet Item
//    @PostMapping
//    public ResponseEntity<ClosetItemsResponseDto> createClosetItem(
//            @Valid @RequestBody ClosetItemsRequestDto requestDto) {
//
//        ClosetItemsResponseDto responseDto = closetItemsService.createClosetItem((requestDto));
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
//
//    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ClosetItemsResponseDto> createClosetItem(
            @RequestPart("data") @Valid ClosetItemsRequestDto requestDto,
            @RequestPart("image") MultipartFile imageFile) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(closetItemsService.createClosetItem(requestDto, imageFile));
    }

    // Get Closet Item By ID
    @GetMapping("/{id}")
    public ResponseEntity<ClosetItemsResponseDto> getClosetItemById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                closetItemsService.getClosetItemById(id));
    }

    // Get All Closet Items
    @GetMapping
    public ResponseEntity<List<ClosetItemsResponseDto>> getAllClosetItems() {

        return ResponseEntity.ok(
                closetItemsService.getAllClosetItems());
    }

    // Get Closet Items By User ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ClosetItemsResponseDto>> getClosetItemsByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                closetItemsService.getClosetItemsByUserId(userId));
    }

    // Update Closet Item
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ClosetItemsResponseDto> updateClosetItem(
            @PathVariable Long id,
            @RequestPart("data") @Valid ClosetItemsRequestDto requestDto,
            @RequestPart(value = "image", required = false) MultipartFile imageFile) {
        return ResponseEntity.ok(closetItemsService.updateClosetItem(id, requestDto, imageFile));
    }

    // Delete Closet Item (Soft Delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClosetItem(
            @PathVariable Long id) {

        closetItemsService.deleteClosetItem(id);

        return ResponseEntity.noContent().build();
    }
}
