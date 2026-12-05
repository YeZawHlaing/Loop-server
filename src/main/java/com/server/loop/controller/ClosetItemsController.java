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

import com.server.loop.dto.requestDto.ClosetItemsRequestDto;
import com.server.loop.dto.responseDto.ClosetItemsResponseDto;
import com.server.loop.service.ClosetItemsService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/closet-items")
public class ClosetItemsController {

    private final ClosetItemsService closetItemsService;

    // Create Closet Item
    @PostMapping
    public ResponseEntity<ClosetItemsResponseDto> createClosetItem(
            @Valid @RequestBody ClosetItemsRequestDto requestDto) {

        ClosetItemsResponseDto responseDto = closetItemsService.createClosetItem((requestDto));

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);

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
    @PutMapping("/{id}")
    public ResponseEntity<ClosetItemsResponseDto> updateClosetItem(
            @PathVariable Long id,
            @Valid @RequestBody ClosetItemsRequestDto requestDto) {

        return ResponseEntity.ok(
                closetItemsService.updateClosetItem(id, requestDto));
    }

    // Delete Closet Item (Soft Delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClosetItem(
            @PathVariable Long id) {

        closetItemsService.deleteClosetItem(id);

        return ResponseEntity.noContent().build();
    }
}
