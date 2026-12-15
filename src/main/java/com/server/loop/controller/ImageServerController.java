package com.server.loop.controller;

import com.server.loop.dto.requestDto.ImageServerRequestDto;
import com.server.loop.dto.responseDto.ImageServerResponseDto;
import com.server.loop.service.ImageServerService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/image-servers")
@AllArgsConstructor
public class ImageServerController {

    private final ImageServerService imageServerService;

    // Create ImageServer
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImageServerResponseDto> createImageServer(
            @Valid @RequestPart("dto") ImageServerRequestDto dto,
            @RequestPart(value = "images", required = false)
            List<MultipartFile> images
    ) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                imageServerService.createImageServer(dto, images)
        );
    }

    // Get ImageServer By ID
    @GetMapping("/{imageServerId}")
    public ResponseEntity<ImageServerResponseDto> getImageServerById(
            @PathVariable Long imageServerId
    ) {

        return ResponseEntity.ok(
                imageServerService.getImageServerById(imageServerId)
        );
    }

    // Get All ImageServers
    @GetMapping
    public ResponseEntity<List<ImageServerResponseDto>> getAllImageServers() {

        return ResponseEntity.ok(
                imageServerService.getAllImageServers()
        );
    }

    // Get ImageServers By User ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ImageServerResponseDto>> getImageServersByUserId(
            @PathVariable Long userId
    ) {

        return ResponseEntity.ok(
                imageServerService.getImageServersByUserId(userId)
        );
    }

    // Update ImageServer
    @PutMapping(
            value = "/{imageServerId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ImageServerResponseDto> updateImageServer(
            @PathVariable Long imageServerId,
            @Valid @RequestPart("dto") ImageServerRequestDto dto,
            @RequestPart(value = "images", required = false)
            List<MultipartFile> images
    ) {

        return ResponseEntity.ok(
                imageServerService.updateImageServer(
                        imageServerId,
                        dto,
                        images
                )
        );
    }

    // Delete ImageServer
    @DeleteMapping("/{imageServerId}")
    public ResponseEntity<Void> deleteImageServer(
            @PathVariable Long imageServerId
    ) {

        imageServerService.deleteImageServer(imageServerId);

        return ResponseEntity.noContent().build();
    }
}
