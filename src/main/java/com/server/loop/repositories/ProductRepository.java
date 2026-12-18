package com.server.loop.repositories;

import com.server.loop.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByPageId(Long pageId);
}
