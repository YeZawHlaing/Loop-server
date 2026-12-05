package com.server.loop.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.server.loop.models.ClosetItems;

public interface ClosetItemRepository extends JpaRepository<ClosetItems, Long> {
    // to find closetItem by userid
    List<ClosetItems> findByUser_Id(Long userId);
}
