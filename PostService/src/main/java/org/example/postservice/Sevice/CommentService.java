package org.example.postservice.Sevice;



import org.example.share_persistence.RequestBean.CommentRequestBean;
import org.example.share_persistence.ResponseBean.CommentResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public interface CommentService {
    CommentResponseBean commentOnPost(UUID postId, CommentRequestBean commentRequest);

    Page<CommentResponseBean> getCommentsByPost(UUID postId, Pageable pageable);


    CommentResponseBean updateComment(UUID commentId, String newText, UUID userId);

    Map<String,Object> deleteComment(UUID commentId, UUID userId);
}
