package com.server.loop.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.server.loop.common.constant.Status;
import com.server.loop.models.Place;

public interface PlaceRepository extends JpaRepository<Place, Long> {

    List<Place> findAllByStatusNotOrderByIdAsc(Status status);

    Optional<Place> findByIdAndStatusNot(Long id, Status status);

    Optional<Place> findByPlaceNameIgnoreCaseAndStatusNot(
            String placeName, Status status);

    boolean existsByPlaceNameIgnoreCaseAndStatusNot(
            String placeName, Status status);

    boolean existsByPlaceNameIgnoreCaseAndIdNotAndStatusNot(
            String placeName, Long id, Status status);
}
