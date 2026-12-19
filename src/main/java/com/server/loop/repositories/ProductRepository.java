package com.server.loop.repositories;

import com.server.loop.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByPageId(Long pageId);

    @Query("""
        SELECT p
        FROM Product p
        WHERE (:height BETWEEN p.minHeight AND p.maxHeight)
          AND (:weight BETWEEN p.minWeight AND p.maxWeight)
    """)
    List<Product> findByBodyMetrics(
            @Param("height") Double height,
            @Param("weight") Double weight
    );
}