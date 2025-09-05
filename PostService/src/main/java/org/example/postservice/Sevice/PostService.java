package org.example.postservice.Sevice;



import org.example.share_persistence.Entity.User;
import org.example.share_persistence.RequestBean.PostRequestBean;
import org.example.share_persistence.ResponseBean.PostResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.Map;
import java.util.UUID;

@Service
public interface PostService {
    // get logged-in user from JWT
    User getLoggedInUser(String token);

    Map<String,Object> createPost(String token, PostRequestBean postRequest);
    Page<PostResponseBean> getAllPostsByUser(UUID userId, Pageable pageable);
    Map<String,Object> deletePost(String token ,UUID postId) throws AccessDeniedException;
    Map<String,Object> updatePost(String token,UUID postId, PostRequestBean postRequest) throws AccessDeniedException;
    Map<String,Object> patchPost(String token,UUID postId, PostRequestBean postRequest) throws AccessDeniedException;

}
