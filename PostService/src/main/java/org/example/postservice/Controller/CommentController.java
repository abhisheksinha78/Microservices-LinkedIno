package org.example.postservice.Controller;


import lombok.RequiredArgsConstructor;

import org.example.postservice.Sevice.CommentService;
import org.example.share_persistence.RequestBean.CommentRequestBean;
import org.example.share_persistence.ResponseBean.CommentResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;



@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/{postId}")
    public CommentResponseBean addComment(@PathVariable UUID postId,
                                          @RequestBody CommentRequestBean request) {
        return commentService.commentOnPost(postId, request);
    }

    @GetMapping("/post/{postId}")
    public Page<CommentResponseBean> getCommentsByPost(
            @PathVariable UUID postId,
            Pageable pageable) {
        return commentService.getCommentsByPost(postId, pageable);
    }


    @PutMapping("/{commentId}")
    public CommentResponseBean updateComment(@PathVariable UUID commentId,
                                             @RequestParam String newText,
                                             @RequestParam UUID userId) {
        return commentService.updateComment(commentId, newText, userId);
    }

    @DeleteMapping("/{commentId}")
    public Map<String,Object> deleteComment(@PathVariable UUID commentId,
                                            @RequestParam UUID userId) {
        return commentService.deleteComment(commentId, userId);
    }
}
