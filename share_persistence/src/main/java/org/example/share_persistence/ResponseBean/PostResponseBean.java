package org.example.share_persistence.ResponseBean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PostResponseBean {
    private UUID id;
    private String content;
    private LocalDateTime postedAt;
    private List<CommentResponseBean> comments;
    private List<LikeResponseBean> likes;
}
