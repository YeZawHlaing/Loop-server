package com.server.loop.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.server.loop.common.constant.Status;
import com.server.loop.models.TrendingOutfit;

public interface TrendingOutfitRepository extends JpaRepository<TrendingOutfit, Long> {

    List<TrendingOutfit> findAllByStatus(Status status);

    Optional<TrendingOutfit> findByIdAndStatus(Long id, Status status);

    @Query("""
            SELECT t
            FROM TrendingOutfit t
            JOIN t.hashtag h
            JOIN h.posts p
            LEFT JOIN t.votes v
            WHERE p.id = :postId
            GROUP BY t
            ORDER BY COUNT(v) DESC, t.trendingScore DESC
            """)
    List<TrendingOutfit> findTrendingByPostHashtags(@Param("postId") Long postId);
}
