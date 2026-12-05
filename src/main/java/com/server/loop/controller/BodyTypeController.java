package com.server.loop.controller;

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

import com.server.loop.dto.requestDto.BodyTypeRequestDto;
import com.server.loop.dto.responseDto.BodyTypeResponseDto;
import com.server.loop.service.BodyTypeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/body-types")
@RequiredArgsConstructor
public class BodyTypeController {

    private final BodyTypeService bodyTypeService;

    // Create Body Type
    @PostMapping
    public ResponseEntity<BodyTypeResponseDto> createBodyType(
            @Valid @RequestBody final BodyTypeRequestDto requestDto) {

        BodyTypeResponseDto responseDto = bodyTypeService.createBodyType(requestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    // Get Body Type By ID
    @GetMapping("/{id}")
    public ResponseEntity<BodyTypeResponseDto> getBodyTypeById(
            @PathVariable final Long id) {

        BodyTypeResponseDto responseDto = bodyTypeService.getBodyTypeById(id);

        return ResponseEntity.ok(responseDto);
    }

    // Get Body Type By Name
    @GetMapping("/name/{bodyTypeName}")
    public ResponseEntity<BodyTypeResponseDto> getBodyTypeByName(
            @PathVariable final String bodyTypeName) {

        BodyTypeResponseDto responseDto = bodyTypeService.getBodyTypeByName(bodyTypeName);

        return ResponseEntity.ok(responseDto);
    }

    // Get All Body Types
    @GetMapping
    public ResponseEntity<List<BodyTypeResponseDto>> getAllBodyTypes() {

        List<BodyTypeResponseDto> responseDto = bodyTypeService.getAllBodyTypes();

        return ResponseEntity.ok(responseDto);
    }

    // Update Body Type
    @PutMapping("/{id}")
    public ResponseEntity<BodyTypeResponseDto> updateBodyType(
            @PathVariable final Long id,
            @Valid @RequestBody final BodyTypeRequestDto requestDto) {

        BodyTypeResponseDto responseDto = bodyTypeService.updateBodyType(id, requestDto);

        return ResponseEntity.ok(responseDto);
    }

    // Delete Body Type
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBodyType(
            @PathVariable final Long id) {

        bodyTypeService.deleteBodyType(id);

        return ResponseEntity.noContent().build();
    }
}
