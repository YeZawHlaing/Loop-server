package com.server.loop.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.server.loop.models.ProfileHashtag;

import java.util.List;
import java.util.Optional;

public interface ProfileHashtagRepository extends JpaRepository<ProfileHashtag, Long> {

    List<ProfileHashtag> findAllByProfile_Id(Long profileId);

    long countByProfile_User_Id(Long userId);

    Optional<ProfileHashtag> findByProfile_IdAndHashtag_Id(
            Long profileId,
            Long hashtagId
    );

    boolean existsByProfile_IdAndHashtag_Id(
            Long profileId,
            Long hashtagId
    );
}
