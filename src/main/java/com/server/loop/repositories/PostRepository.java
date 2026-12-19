package com.server.loop.repositories;

import com.server.loop.models.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    // Get posts by user ID
    List<Post> findByUser_Id(Long userId);

    // Get posts by hashtag ID
    List<Post> findByHashtags_Id(Long hashtagId);

    // Explore feed: posts whose sourceProduct fits user's height & weight, ordered by most liked
    @Query("""
        SELECT p
        FROM Post p
        JOIN p.sourceProduct prod
        LEFT JOIN p.likes l
        WHERE (:height BETWEEN prod.minHeight AND prod.maxHeight)
          AND (:weight BETWEEN prod.minWeight AND prod.maxWeight)
        GROUP BY p.id
        ORDER BY COUNT(l.id) DESC, p.id DESC
    """)
    Page<Post> findExplorePostsByBodyMetrics(
            @Param("height") Double height,
            @Param("weight") Double weight,
            Pageable pageable
    );

    // Related posts: same hashtag, excludes clicked post, fits user's height & weight, ordered by most liked
    @Query("""
        SELECT p
        FROM Post p
        JOIN p.sourceProduct prod
        JOIN p.hashtags h
        LEFT JOIN p.likes l
        WHERE h.id = :hashtagId
          AND p.id <> :excludePostId
          AND (:height BETWEEN prod.minHeight AND prod.maxHeight)
          AND (:weight BETWEEN prod.minWeight AND prod.maxWeight)
        GROUP BY p.id
        ORDER BY COUNT(l.id) DESC, p.id DESC
    """)
    Page<Post> findRelatedPostsByHashtagAndBodyMetrics(
            @Param("hashtagId") Long hashtagId,
            @Param("excludePostId") Long excludePostId,
            @Param("height") Double height,
            @Param("weight") Double weight,
            Pageable pageable
    );
}