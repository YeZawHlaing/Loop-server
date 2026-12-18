package com.server.loop.repositories;

import com.server.loop.models.Page;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PageRepository extends JpaRepository<Page, Long> {

    Optional<Page> findByPageNameIgnoreCase(String pageName);

    @Query("""
            SELECT DISTINCT p
            FROM Page p
            JOIN p.products prod
            JOIN prod.hashtags h
            JOIN h.posts post
            WHERE post.id = :postId
            """)
    List<Page> findDistinctPagesByPostHashtags(@Param("postId") Long postId);
}
