package org.example.share_persistence.RequestBean;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommentRequestBean {
    @NotNull(message = "give comment")
    @Size(min = 1, max = 100)
    @NotBlank(message = "give comment")
    private String text;
    private UUID userId;
}
