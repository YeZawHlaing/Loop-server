package com.server.loop.service.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.server.loop.common.constant.Status;
import com.server.loop.dto.requestDto.NotificationRequestDto;
import com.server.loop.dto.responseDto.NotificationResponseDto;
import com.server.loop.models.Notification;
import com.server.loop.models.User;
import com.server.loop.repositories.NotificationRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.NotificationService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional

public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    // Create Notification
    @Override
    public NotificationResponseDto createNotification(NotificationRequestDto requestDto) {

        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found with id: " + requestDto.getUserId()));

        Notification notification = new Notification();
        notification.setText(requestDto.getText());
        notification.setRead(false);
        notification.setUser(user);
        notification.setStatus(Status.ACTIVE);

        Notification savedNotification = notificationRepository.save(notification);

        return mapToResponseDto(savedNotification);
    }

    // Get All Notifications
    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponseDto> getAllNotifications() {

        return notificationRepository
                .findAllByStatusNotOrderByIdAsc(Status.INACTIVE)
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    // Get Notification By ID
    @Override
    @Transactional(readOnly = true)
    public NotificationResponseDto getNotificationById(Long id) {

        Notification notification = notificationRepository
                .findByIdAndStatusNot(id, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Notification not found with id: " + id));

        return mapToResponseDto(notification);
    }

    // Update Notification
    @Override
    public NotificationResponseDto updateNotification(
            Long id, NotificationRequestDto requestDto) {

        Notification notification = notificationRepository
                .findByIdAndStatusNot(id, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Notification not found with id: " + id));

        notification.setText(requestDto.getText());

        Notification updatedNotification = notificationRepository.save(notification);

        return mapToResponseDto(updatedNotification);
    }

    // Mark Notification As Read
    @Override
    public NotificationResponseDto markAsRead(Long id) {

        Notification notification = notificationRepository
                .findByIdAndStatusNot(id, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Notification not found with id: " + id));

        notification.setRead(true);

        Notification updatedNotification = notificationRepository.save(notification);

        return mapToResponseDto(updatedNotification);
    }

    // Soft Delete Notification
    @Override
    public void deleteNotification(Long id) {

        Notification notification = notificationRepository
                .findByIdAndStatusNot(id, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Notification not found with id: " + id));

        notification.setStatus(Status.INACTIVE);

        notificationRepository.save(notification);
    }

    // Entity To Response DTO
    private NotificationResponseDto mapToResponseDto(Notification notification) {

        return NotificationResponseDto.builder()
                .id(notification.getId())
                .text(notification.getText())
                .isRead(notification.isRead())
                .userId(notification.getUser().getId())
                .status(notification.getStatus())
                .build();
    }
}
