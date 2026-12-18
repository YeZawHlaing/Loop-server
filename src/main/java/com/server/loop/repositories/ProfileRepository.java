package com.server.loop.repositories;

import com.server.loop.models.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfileRepository
        extends JpaRepository<Profile, Long> {

    Optional<Profile> findByProfileNameIgnoreCase(String profileName);

    boolean existsByUser_Id(Long userId);

    Optional<Profile> findByUser_Id(Long userId);
}