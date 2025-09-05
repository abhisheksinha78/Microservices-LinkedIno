package org.example.postservice.Sevice;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.example.share_persistence.AuthDetails.JwtService;


import org.example.share_persistence.Entity.Notification;
import org.example.share_persistence.Entity.Post;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Entity.UserAuthentication;
import org.example.share_persistence.Enum.NotificationType;
import org.example.share_persistence.Exception.UserNotFoundException;
import org.example.share_persistence.MapBuilder.MapBuilder;
import org.example.share_persistence.Repository.*;
import org.example.share_persistence.RequestBean.PostRequestBean;
import org.example.share_persistence.ResponseBean.CommentResponseBean;
import org.example.share_persistence.ResponseBean.LikeResponseBean;
import org.example.share_persistence.ResponseBean.PostResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final connectionRepository connectionRepository;
    private final NotificationRepository notificationRepository;
    private final JwtService jwtService;
    private final UserAuthenticationRepository userAuthenticationRepository;

    // get logged-in user from JWT
    @Override
    public User getLoggedInUser(String token) {
        String jwt = token.replace("Bearer ", "");
        String username = jwtService.extractUsername(jwt);

        UserAuthentication auth = userAuthenticationRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Logged-in user not found"));

        return auth.getUser();
    }

    @Override
    @Transactional
    public Map<String,Object> createPost(String token, PostRequestBean postRequest) {
        User user1 = getLoggedInUser(token);
        User user = userRepository.findById(user1.getId()).orElseThrow(() -> new UserNotFoundException("User not found"));


        Post post = Post.builder()
                .content(postRequest.getContent())
                .postedAt(postRequest.getPostedAt() != null ? postRequest.getPostedAt() : LocalDateTime.now())
                .user(user)
                .build();

        post = postRepository.save(post);


        var connectedUsers = connectionRepository.findConnectedUsersBidirectional(user.getId());

        for (User connectedUser : connectedUsers) {
            Notification notification = Notification.builder()
                    .user(connectedUser)
                    .message(user.getName() + " posted a new update")
                    .type(NotificationType.POST)
                    .createdAt(LocalDateTime.now())
                    .build();
            notificationRepository.save(notification);
        }

        Map<String,Object> response = new HashMap<>();
        response.put("success",true);
        response.put("message","your post has been created");

        return response;
    }

    @Override
    @Transactional
    public Page<PostResponseBean> getAllPostsByUser(UUID userId, Pageable pageable) {
        Page<Post> posts = postRepository.findByUser_IdOrderByPostedAtDesc(userId, pageable);

        if (posts.isEmpty()) {
            throw new RuntimeException("No posts found for userId: " + userId);
        }

        return posts.map(this::mapPostToPostResponse);
    }



    @Transactional
    @Override
    public Map<String,Object> deletePost(String token, UUID postId) throws AccessDeniedException {

        User user = getLoggedInUser(token);

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new UserNotFoundException("Post not found with ID: " + postId));

        // check if the post belongs to the logged-in user
        if (!post.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not allowed to delete this post");
        }

        postRepository.delete(post);

        return MapBuilder.of("message", "Post with ID " + postId + " has been deleted successfully by user " + user.getId());
    }

    @Override
    @Transactional
    public Map<String,Object> updatePost(String token, UUID postId, PostRequestBean postRequest) throws AccessDeniedException {
        User user = getLoggedInUser(token);

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found with ID: " + postId));

        // Ensure the logged-in user owns the post
        if (!post.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not allowed to update this post");
        }

        // Full update — overwrite existing values
        post.setContent(postRequest.getContent());
        post.setPostedAt(postRequest.getPostedAt() != null ? postRequest.getPostedAt() : LocalDateTime.now());

        postRepository.save(post);
        Map<String,Object> response = new HashMap<>();
        response.put("success",true);
        response.put("message","your post has been updated fully");

        return response;
    }

    @Override
    @Transactional
    public Map<String,Object> patchPost(String token ,UUID postId, PostRequestBean postRequest) throws AccessDeniedException {
        User user = getLoggedInUser(token);
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (!post.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not allowed to update this post");
        }

        if (postRequest.getContent() != null) {
            post.setContent(postRequest.getContent());
        }
        if (postRequest.getPostedAt() != null) {
            post.setPostedAt(postRequest.getPostedAt());
        }

        post = postRepository.save(post);
        Map<String,Object> response = new HashMap<>();
        response.put("success",true);
        response.put("message","your post has been updated");

        return response;
    }


    private PostResponseBean mapPostToPostResponse(Post post) {
        return PostResponseBean.builder()
                .id(post.getId())
                .content(post.getContent())
                .postedAt(post.getPostedAt())
                .comments(post.getComments().stream()
                        .map(c -> CommentResponseBean.builder()
                                .id(c.getId())
                                .text(c.getText())
                                .userId(c.getUser().getId())
                                .build())
                        .collect(Collectors.toList()))
                .likes(post.getLikes().stream()
                        .map(l -> LikeResponseBean.builder()
                                .id(l.getId())
                                .userId(l.getUser().getId())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }


}
