package org.example.share_persistence.RequestBean;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PostRequestBean {
    @NotNull@NotBlank(message = "content is required")
    @Size(min = 1, max = 100)
    @NotBlank(message = "content is required")
    private String content;
    private LocalDateTime postedAt=LocalDateTime.now();
    private List<CommentRequestBean> comments;
    private List<LikeResquestBean> likes;
}
