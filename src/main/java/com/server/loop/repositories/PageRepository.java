package com.server.loop.repositories;

import com.server.loop.models.Page;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PageRepository extends JpaRepository<Page, Long> {

    Optional<Page> findByPageNameIgnoreCase(String pageName);
}
