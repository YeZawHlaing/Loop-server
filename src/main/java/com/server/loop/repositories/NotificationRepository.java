package com.server.loop.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.server.loop.common.constant.Status;
import com.server.loop.models.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findAllByStatusNotOrderByIdAsc(Status status);

    Optional<Notification> findByIdAndStatusNot(Long id, Status status);
}
