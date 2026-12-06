package com.server.loop.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.server.loop.models.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByTelegramUserId(Long telegramUserId);

    boolean existsByTelegramUserId(Long telegramUserId);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // for UpdateUser()
    boolean existsByUsernameAndIdNot(String username, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);
}