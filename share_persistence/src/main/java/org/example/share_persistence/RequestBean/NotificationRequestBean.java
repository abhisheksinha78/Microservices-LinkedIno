package org.example.share_persistence.RequestBean;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NotificationRequestBean {
    @NotBlank(message = "Notification message cannot be blank")
    private String message;

    private boolean read;

    private LocalDateTime createdAt = LocalDateTime.now();

    private String userName;
}

