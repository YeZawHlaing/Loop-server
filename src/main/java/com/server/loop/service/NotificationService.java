package com.server.loop.service;

import java.util.List;

import com.server.loop.dto.requestDto.NotificationRequestDto;
import com.server.loop.dto.responseDto.NotificationResponseDto;

public interface NotificationService {
    NotificationResponseDto createNotification(NotificationRequestDto requestDto);

    List<NotificationResponseDto> getAllNotifications();

    NotificationResponseDto getNotificationById(Long id);

    NotificationResponseDto updateNotification(Long id, NotificationRequestDto requestDto);

    void deleteNotification(Long id);

    NotificationResponseDto markAsRead(Long id);

}
