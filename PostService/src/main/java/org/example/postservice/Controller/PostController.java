package org.example.postservice.Controller;


import lombok.RequiredArgsConstructor;

import org.example.postservice.Sevice.CommentService;
import org.example.postservice.Sevice.LikeService;
import org.example.postservice.Sevice.PostService;
import org.example.share_persistence.RequestBean.PostRequestBean;
import org.example.share_persistence.ResponseBean.PostResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final LikeService likeService;
    private final CommentService commentService;

    @PostMapping
    public Map<String,Object> createPost(@RequestHeader("Authorization") String token,@RequestBody PostRequestBean postRequest) {
        return postService.createPost(token,postRequest);
    }
    @GetMapping("/all")
    public Page<PostResponseBean> getAllPosts(
            @RequestParam UUID userId,
            Pageable pageable) {
        return postService.getAllPostsByUser(userId, pageable);
    }
//    @PostMapping("/{postId}/like")
//    public Map<String,Object> likePost(@PathVariable UUID postId,
//                                       @RequestBody LikeResquestBean likeRequest) {
//        return likeService.likePost(postId, likeRequest);
//
//    }
//
//    @PostMapping("/{postId}/comment")
//    public CommentResponseBean commentOnPost(@PathVariable UUID postId,
//                                             @RequestBody CommentRequestBean commentRequest) {
//        CommentResponseBean response = commentService.commentOnPost(postId, commentRequest);
//        return response;
//    }

    @DeleteMapping("/{postId}")
    public Map<String,Object> deletePost(@RequestHeader("Authorization") String token,@PathVariable UUID postId) throws AccessDeniedException {
        return  postService.deletePost(token ,postId);

    }

    @PutMapping("/{postId}")
    public Map<String,Object> updatePost(
            @RequestHeader("Authorization") String token,
            @PathVariable UUID postId,
            @RequestBody PostRequestBean postRequest) throws AccessDeniedException {
        return postService.updatePost(token,postId, postRequest);

    }

    @PatchMapping("/{postId}")
    public Map<String,Object> patchPost(
            @RequestHeader("Authorization") String token,
            @PathVariable UUID postId,
            @RequestBody PostRequestBean postRequest) throws AccessDeniedException {
       return   postService.patchPost(token,postId, postRequest);

    }

}
