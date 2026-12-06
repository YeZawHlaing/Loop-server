package com.server.loop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.server.loop.dto.requestDto.NotificationRequestDto;
import com.server.loop.dto.responseDto.NotificationResponseDto;
import com.server.loop.service.NotificationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    // Create Notification
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationResponseDto createNotification(
            @Valid @RequestBody NotificationRequestDto requestDto) {

        return notificationService.createNotification(requestDto);
    }

    // Get All Notifications
    @GetMapping
    public List<NotificationResponseDto> getAllNotifications() {

        return notificationService.getAllNotifications();
    }

    // Get Notification By ID
    @GetMapping("/{id}")
    public NotificationResponseDto getNotificationById(
            @PathVariable Long id) {

        return notificationService.getNotificationById(id);
    }

    // Update Notification
    @PutMapping("/{id}")
    public NotificationResponseDto updateNotification(
            @PathVariable Long id,
            @Valid @RequestBody NotificationRequestDto requestDto) {

        return notificationService.updateNotification(id, requestDto);
    }

    // Mark Notification As Read
    @PatchMapping("/{id}/read")
    public NotificationResponseDto markAsRead(
            @PathVariable Long id) {

        return notificationService.markAsRead(id);
    }

    // Delete Notification
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNotification(
            @PathVariable Long id) {

        notificationService.deleteNotification(id);
    }
}
