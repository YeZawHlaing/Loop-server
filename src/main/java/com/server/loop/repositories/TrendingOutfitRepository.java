package com.server.loop.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.server.loop.common.constant.Status;
import com.server.loop.models.TrendingOutfit;

public interface TrendingOutfitRepository extends JpaRepository<TrendingOutfit, Long> {

    List<TrendingOutfit> findAllByStatus(Status status);

    Optional<TrendingOutfit> findByIdAndStatus(Long id, Status status);
}
