package com.server.loop.repositories;

import com.server.loop.models.Page;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PageRepository extends JpaRepository<Page,Long> {
}
