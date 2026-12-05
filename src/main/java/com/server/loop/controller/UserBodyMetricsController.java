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

import com.server.loop.dto.requestDto.UserBodyMetricsRequestDto;
import com.server.loop.dto.responseDto.UserBodyMetricsResponseDto;
import com.server.loop.service.UserBodyMetricsService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/user-body-metrics")
@RequiredArgsConstructor

public class UserBodyMetricsController {

    private final UserBodyMetricsService userBodyMetricsService;

    // Create User Body Metrics
    @PostMapping
    public ResponseEntity<UserBodyMetricsResponseDto> createUserBodyMetrics(
            @Valid @RequestBody final UserBodyMetricsRequestDto requestDto) {
        final UserBodyMetricsResponseDto responseDto = userBodyMetricsService
                .createUserBodyMetrics(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    // Get User Body Metrics by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserBodyMetricsResponseDto> getUserBodyMetricsById(
            @PathVariable final Long id) {
        final UserBodyMetricsResponseDto responseDto = userBodyMetricsService
                .getUserBodyMetricsById(id);
        return ResponseEntity.ok(responseDto);
    }

    // Get User Body Metrics by User ID
    @GetMapping("/users/{userId}")
    public ResponseEntity<UserBodyMetricsResponseDto> getUserBodyMetricsByUserId(
            @PathVariable final Long userId) {
        final UserBodyMetricsResponseDto responseDto = userBodyMetricsService
                .getUserBodyMetricsByUserId(userId);
        return ResponseEntity.ok(responseDto);
    }

    // Get All User Body Metrics
    @GetMapping
    public ResponseEntity<List<UserBodyMetricsResponseDto>> getAllUserBodyMetrics() {

        final List<UserBodyMetricsResponseDto> responseList = userBodyMetricsService.getAllUserBodyMetrics();

        return ResponseEntity.ok(responseList);
    }

    // Update User Body Metrics
    @PutMapping("/{id}")
    public ResponseEntity<UserBodyMetricsResponseDto> updateUserBodyMetrics(
            @PathVariable final Long id,
            @Valid @RequestBody final UserBodyMetricsRequestDto requestDto) {
        final UserBodyMetricsResponseDto responseDto = userBodyMetricsService
                .updateUserBodyMetrics(id, requestDto);
        return ResponseEntity.ok(responseDto);
    }

    // Delete User Body Metrics
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserBodyMetrics(@PathVariable final Long id) {

        userBodyMetricsService.deleteUserBodyMetrics(id);

        return ResponseEntity.noContent().build();
    }

}
