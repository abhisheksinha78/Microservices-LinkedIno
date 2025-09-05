package org.example.postservice.Sevice;


import org.example.share_persistence.Entity.User;
import org.example.share_persistence.ResponseBean.LikeResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public interface LikeService {
    // get logged-in user from JWT
    User getLoggedInUser(String token);

//    Map<String,Object>likePost(UUID postId, LikeResquestBean likeRequest);


    EntityModel<Map<String,Object>> likePost(UUID postId, String token);

    // Get likes for a post (paged)
    Page<EntityModel<LikeResponseBean>> getLikesForPost(UUID postId, String token, Pageable pageable);

    Page<EntityModel<LikeResponseBean>> getAllLikesForPost(UUID postId, String token, Pageable pageable);


    void deleteLike(UUID likeId, String token);
//    Page<LikeResponseBean> getLikesForPost(UUID postId, Pageable pageable);
//
//    LikeResponseBean updateLike(UUID likeId, LikeResquestBean likeRequest);
//
//    Map<String,Object> deleteLike(UUID likeId);
}
