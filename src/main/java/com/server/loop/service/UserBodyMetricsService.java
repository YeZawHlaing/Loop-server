package com.server.loop.service;

import java.util.List;

import com.server.loop.dto.requestDto.UserBodyMetricsRequestDto;
import com.server.loop.dto.responseDto.UserBodyMetricsResponseDto;

public interface UserBodyMetricsService {

    // Create a new user body metrics record
    UserBodyMetricsResponseDto createUserBodyMetrics(
            UserBodyMetricsRequestDto requestDto);

    // Get user body metrics by user ID
    UserBodyMetricsResponseDto getUserBodyMetricsByUserId(
            Long userId);

    // Get user body metrics by body metrics ID
    UserBodyMetricsResponseDto getUserBodyMetricsById(
            Long id);

    // Get all user body metrics
    List<UserBodyMetricsResponseDto> getAllUserBodyMetrics();

    // Update user body metrics by body metrics ID
    UserBodyMetricsResponseDto updateUserBodyMetrics(
            Long id, UserBodyMetricsRequestDto requestDto);

    // Delete user body metrics by body metrics ID
    void deleteUserBodyMetrics(Long id);

}
