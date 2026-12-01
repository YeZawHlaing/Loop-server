package com.server.loop.repositories;

import com.server.loop.common.constant.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import com.server.loop.models.HashtagTier;
import java.util.List;
import java.util.Optional;

public interface HashtagTierRepository extends JpaRepository<HashtagTier, Long> {

    List<HashtagTier> findAllByStatusNotOrderByTierNumberAsc(Status status);

    Optional<HashtagTier> findByIdAndStatusNot(Long id, Status status);

    boolean existsByTierNumberAndStatusNot(Integer tierNumber, Status status);

    boolean existsByTierNumberAndIdNotAndStatusNot(Integer tierNumber, Long id, Status status);
}