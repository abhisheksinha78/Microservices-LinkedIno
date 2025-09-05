package org.example.share_persistence.Repository;


import org.example.share_persistence.Entity.Like;
import org.example.share_persistence.Entity.Post;
import org.example.share_persistence.Entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LikeRepository extends JpaRepository<Like, UUID> {
    boolean existsByPostAndUser(Post post, User user);

    Page<Like> findByPost(Post post, Pageable pageable);



}
