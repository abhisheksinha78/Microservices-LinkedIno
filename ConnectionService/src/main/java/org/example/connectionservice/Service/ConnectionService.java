package org.example.connectionservice.Service;


import org.example.share_persistence.Entity.User;
import org.example.share_persistence.RequestBean.ConnectionRequestBean;
import org.example.share_persistence.ResponseBean.ConnectionResponseBean;
import org.example.share_persistence.ResponseBean.UserResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ConnectionService {


    User getLoggedInUser(String token);

    ConnectionResponseBean sendConnectionRequest(ConnectionRequestBean request, String token);

    ConnectionResponseBean acceptConnectionRequest(UUID connectionId, String token);

    ConnectionResponseBean rejectConnectionRequest(UUID connectionId, String token);

    Page<ConnectionResponseBean> getConnectionsByStatus(String status, String token, Pageable pageable);

    List<UserResponseBean> getAcceptedConnections(UUID userId);

    Map<String, Object> deleteConnection(UUID connectionId, String token);
}
