package com.server.loop.repositories;

import com.server.loop.models.ImageServer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImageServerRepository extends JpaRepository<ImageServer,Long> {
    List<ImageServer> findByUploadedBy_Id(Long userId);
}
