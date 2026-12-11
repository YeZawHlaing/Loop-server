package com.server.loop.repositories;

import com.server.loop.models.Hashtag;
import com.server.loop.models.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post,Long> {

//    List<Post> findByUserId(Long userId);
//    List<Post> findByHashtagId(Long hashTagId);

    // Get posts by user ID
    List<Post> findByUser_Id(Long userId);

    // Get posts by hashtag ID
    List<Post> findByHashtags_Id(Long hashtagId);

}
