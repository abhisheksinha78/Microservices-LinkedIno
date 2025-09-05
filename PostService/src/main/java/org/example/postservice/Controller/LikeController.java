package org.example.postservice.Controller;


import lombok.RequiredArgsConstructor;

import org.example.postservice.Sevice.LikeServiceImpl;
import org.example.share_persistence.ResponseBean.LikeResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;
@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeServiceImpl likeService;

    @PostMapping("/post/{postId}")
    public EntityModel<Map<String,Object>> likePost(
            @PathVariable UUID postId,
            @RequestHeader("Authorization") String token) {
        return likeService.likePost(postId, token);
    }

    @GetMapping("/post/{postId}/likes")
    public Page<EntityModel<LikeResponseBean>> getLikesForPost(
            @PathVariable UUID postId,
            @RequestHeader("Authorization") String token,
            Pageable pageable) {
        return likeService.getLikesForPost(postId, token, pageable);
    }

    @GetMapping("/post/{postId}/all-likes")
    public Page<EntityModel<LikeResponseBean>> getAllLikesForPost(
            @PathVariable UUID postId,
            @RequestHeader("Authorization") String token,
            Pageable pageable) {
        return likeService.getAllLikesForPost(postId, token, pageable);
    }


    @DeleteMapping("/{likeId}")
    public Map<String,String> deleteLike(
            @PathVariable UUID likeId,
            @RequestHeader("Authorization") String token) {
        likeService.deleteLike(likeId, token);
        return Map.of("message", "Like deleted successfully");
    }
}
