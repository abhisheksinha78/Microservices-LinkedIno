package org.example.share_persistence.ResponseBean;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.share_persistence.Enum.NotificationType;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NotificationResponseBean {
    private UUID id;
    private String message;
    private boolean read;
    private LocalDateTime createdAt;
    private String userName;
    private NotificationType notificationType;
}

