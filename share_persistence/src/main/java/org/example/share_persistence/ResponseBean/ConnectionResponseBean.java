package org.example.share_persistence.ResponseBean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.share_persistence.Enum.ConnectionStatus;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ConnectionResponseBean {
    private UUID id;
    private ConnectionStatus connectionType;

    private UUID userId;
    private String userName;

    private UUID connectedUserId;
    private String connectedUserName;
}
