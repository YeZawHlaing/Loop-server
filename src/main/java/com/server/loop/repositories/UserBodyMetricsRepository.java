package com.server.loop.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.server.loop.models.UserBodyMetrics;

public interface UserBodyMetricsRepository extends JpaRepository<UserBodyMetrics, Long> {

    //to find user body metrics by user ID
    Optional<UserBodyMetrics> findByUserId(Long userId);
}
