package com.server.loop.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.server.loop.common.constant.Status;
import com.server.loop.models.ImageServer;

public interface ImageServerRepository extends JpaRepository<ImageServer, Long> {

    List<ImageServer> findAllByStatusNotOrderByIdDesc(Status status);

    List<ImageServer> findAllByUploadedById(Long userId);
}