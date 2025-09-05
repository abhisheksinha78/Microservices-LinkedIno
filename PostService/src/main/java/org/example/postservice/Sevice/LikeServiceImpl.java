package org.example.postservice.Sevice;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.postservice.Controller.LikeController;
import org.example.share_persistence.AuthDetails.JwtService;

import org.example.share_persistence.Entity.Like;
import org.example.share_persistence.Entity.Notification;
import org.example.share_persistence.Entity.Post;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Enum.NotificationType;
import org.example.share_persistence.Exception.UserNotFoundException;
import org.example.share_persistence.Repository.*;
import org.example.share_persistence.ResponseBean.LikeResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final JwtService jwtService;
    private final UserAuthenticationRepository userAuthenticationRepository;

    // Get logged-in user from JWT
    public User getLoggedInUser(String token) {
        String jwt = token.replace("Bearer ", "");
        String username = jwtService.extractUsername(jwt);

        return userAuthenticationRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Logged-in user not found"))
                .getUser();
    }

    @Transactional
    @Override
    public EntityModel<Map<String, Object>> likePost(UUID postId, String token) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        User user = getLoggedInUser(token);

        if (likeRepository.existsByPostAndUser(post, user)) {
            throw new RuntimeException("You have already liked this post");
        }

        Like like = Like.builder()
                .post(post)
                .user(user)
                .build();
        like = likeRepository.save(like);

        post.getLikes().add(like);
        postRepository.save(post);

        // Notification to post owner
        if (!post.getUser().getId().equals(user.getId())) {
            Notification notification = Notification.builder()
                    .user(post.getUser())
                    .message(user.getName() + " liked your post")
                    .createdAt(LocalDateTime.now())
                    .type(NotificationType.LIKE)
                    .build();
            notificationRepository.save(notification);
        }

        Map<String, Object> response = Map.of("message", "Post liked successfully");

        return EntityModel.of(response,
                linkTo(methodOn(LikeController.class).likePost(postId, token)).withSelfRel(),
                linkTo(methodOn(LikeController.class).getLikesForPost(postId, token, Pageable.unpaged())).withRel("likes"));
    }

    // Get likes for a post (paged)
    @Override
    public Page<EntityModel<LikeResponseBean>> getLikesForPost(UUID postId, String token, Pageable pageable) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Page<Like> likePage = likeRepository.findByPost(post, pageable);

        return likePage.map(like -> {
            LikeResponseBean likeBean = LikeResponseBean.builder()
                    .id(like.getId())
                    .userId(like.getUser().getId())
                    .build();

            EntityModel<LikeResponseBean> model = EntityModel.of(likeBean);
            model.add(linkTo(methodOn(LikeController.class)
                    .deleteLike(like.getId(), token))
                    .withRel("delete")
                    .withName("Delete Like (only if yours)"));
            return model;
        });
    }

    // Get all likes for a post (paged with HATEOAS)
    @Override
    public Page<EntityModel<LikeResponseBean>> getAllLikesForPost(UUID postId, String token, Pageable pageable) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Page<Like> likePage = likeRepository.findByPost(post, pageable);

        List<EntityModel<LikeResponseBean>> likeModels = likePage.getContent().stream()
                .map(like -> {
                    LikeResponseBean likeBean = LikeResponseBean.builder()
                            .id(like.getId())
                            .userId(like.getUser().getId())
                            .build();

                    EntityModel<LikeResponseBean> model = EntityModel.of(likeBean);
                    model.add(linkTo(methodOn(LikeController.class)
                            .deleteLike(like.getId(), token))
                            .withRel("delete")
                            .withName("Delete Like (only if yours)"));
                    return model;
                }).collect(Collectors.toList());

        return new PageImpl<>(likeModels, pageable, likePage.getTotalElements());
    }

    @Transactional
    @Override
    public void deleteLike(UUID likeId, String token) {
        Like like = likeRepository.findById(likeId)
                .orElseThrow(() -> new RuntimeException("Like not found"));

        User user = getLoggedInUser(token);

        if (!like.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You can only delete your own likes");
        }

        Post post = like.getPost();
        post.getLikes().remove(like);
        postRepository.save(post);

        likeRepository.delete(like);
    }
}
