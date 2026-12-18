package com.server.loop.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.server.loop.common.constant.Status;
import com.server.loop.models.Vote;

public interface VoteRepository extends JpaRepository<Vote, Long> {

    List<Vote> findAllByStatusNotOrderByIdAsc(Status status);

    Optional<Vote> findByIdAndStatusNot(Long id, Status status);

    List<Vote> findAllByUserIdAndStatusNot(Long userId, Status status);

    List<Vote> findAllByTrendingOutfitIdAndStatusNot(
            Long trendingOutfitId, Status status);

    boolean existsByUserIdAndTrendingOutfitIdAndStatusNot(
            Long userId, Long trendingOutfitId, Status status);

    Optional<Vote> findByUserIdAndTrendingOutfitId(Long userId, Long trendingOutfitId);

    int countByTrendingOutfitId(Long trendingOutfitId);
}
