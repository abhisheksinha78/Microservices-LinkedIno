package org.example.postservice.Sevice;


import lombok.RequiredArgsConstructor;

import org.example.share_persistence.Entity.Comment;
import org.example.share_persistence.Entity.Notification;
import org.example.share_persistence.Entity.Post;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Enum.NotificationType;
import org.example.share_persistence.MapBuilder.MapBuilder;
import org.example.share_persistence.Repository.CommentRepository;
import org.example.share_persistence.Repository.NotificationRepository;
import org.example.share_persistence.Repository.PostRepository;
import org.example.share_persistence.Repository.UserRepository;
import org.example.share_persistence.RequestBean.CommentRequestBean;
import org.example.share_persistence.ResponseBean.CommentResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    @Transactional
    public CommentResponseBean commentOnPost(UUID postId, CommentRequestBean commentRequest) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found with id: " + postId));

        User user = userRepository.findById(commentRequest.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + commentRequest.getUserId()));

        Comment comment = Comment.builder()
                .post(post)
                .user(user)
                .text(commentRequest.getText())
                .build();

        comment = commentRepository.save(comment);

        // Notify post owner if someone else comments
        if (!post.getUser().getId().equals(user.getId())) {
            Notification notification = Notification.builder()
                    .user(post.getUser())
                    .message(user.getName() + " commented on your post")
                    .type(NotificationType.COMMENT)
                    .createdAt(LocalDateTime.now())
                    .build();

            notificationRepository.save(notification);
        }

        return toResponse(comment);
    }

    @Override
    public Page<CommentResponseBean> getCommentsByPost(UUID postId, Pageable pageable) {
        Page<Comment> commentsPage = commentRepository.findByPostId(postId, pageable);

        // Map entity
        return commentsPage.map(this::toResponse);
    }

    @Transactional
    public CommentResponseBean updateComment(UUID commentId, String newText, UUID userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not allowed to edit this comment");
        }

        comment.setText(newText);
        return toResponse(commentRepository.save(comment));
    }

    @Transactional
    public Map<String,Object> deleteComment(UUID commentId, UUID userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getUser().getId().equals(userId) &&
                !comment.getPost().getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not allowed to delete this comment");
        }

        commentRepository.delete(comment);
        Map<String,Object> map = new HashMap<>();
        map.put("succes","true");
        map.put("message","Comment deleted");

        return MapBuilder.of(map);
    }

    private CommentResponseBean toResponse(Comment comment) {
        return CommentResponseBean.builder()
                .id(comment.getId())
                .text(comment.getText())
                .userId(comment.getUser().getId())
                .build();
    }
}