package com.server.loop.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.server.loop.models.BodyType;

public interface BodyTypeRepository extends JpaRepository<BodyType, Long> {

    // to check if body type name already exists
    Optional<BodyType> findByBodyTypeName(String bodyTypeName);
}
