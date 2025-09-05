package org.example.share_persistence.ResponseBean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MessageResponseBean {
    private UUID id;
    private String content;
    private LocalDateTime sentAt;
    private UUID senderId;
    private UUID receiverId;
}
