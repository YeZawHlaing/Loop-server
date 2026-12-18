package com.server.loop.repositories;

import java.util.Collection;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.server.loop.models.Hashtag;
import com.server.loop.common.constant.Status;
import java.util.List;


public interface HashtagRepository extends JpaRepository<Hashtag, Long> {

    List<Hashtag> findAllByStatusNotOrderByIdAsc(Status status);

    Optional<Hashtag> findByIdAndStatusNot(Long id, Status status);

    Optional<Hashtag> findByHashtagNameIgnoreCaseAndStatusNot(String hashtagName, Status status);

    boolean existsByHashtagNameIgnoreCaseAndStatusNot(String hashtagName, Status status);

    boolean existsByHashtagNameIgnoreCaseAndIdNotAndStatusNot(String hashtagName, Long id, Status status);

    Collection<Object> findByTierId(Long tierId);
}
