package org.example.connectionservice.Service;



import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.share_persistence.AuthDetails.JwtService;
import org.example.share_persistence.Entity.Connection;
import org.example.share_persistence.Entity.Notification;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Entity.UserAuthentication;
import org.example.share_persistence.Enum.ConnectionStatus;
import org.example.share_persistence.Enum.NotificationType;
import org.example.share_persistence.Exception.UserNotFoundException;
import org.example.share_persistence.Repository.NotificationRepository;
import org.example.share_persistence.Repository.UserAuthenticationRepository;
import org.example.share_persistence.Repository.UserRepository;
import org.example.share_persistence.Repository.connectionRepository;
import org.example.share_persistence.RequestBean.ConnectionRequestBean;
import org.example.share_persistence.ResponseBean.ConnectionResponseBean;
import org.example.share_persistence.ResponseBean.UserResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ConnectionServiceImpl implements ConnectionService {

    private final connectionRepository connectionRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final JwtService jwtService;
    private final UserAuthenticationRepository userAuthenticationRepository;

    // get logged-in user from JWT
    @Override
    public User getLoggedInUser(String token) {
        String jwt = token.replace("Bearer ", "");
        String username = jwtService.extractUsername(jwt);

        UserAuthentication auth = userAuthenticationRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Logged-in user not found"));

        return auth.getUser();
    }
    @Transactional
    @Override
    public ConnectionResponseBean sendConnectionRequest(ConnectionRequestBean request, String token) {
        User sender = getLoggedInUser(token);

        // no self connection
        if (sender.getId().equals(request.getConnectedUserId())) {
            throw new RuntimeException("You cannot connect with yourself");
        }

        User receiver = userRepository.findById(request.getConnectedUserId())
                .orElseThrow(() -> new UserNotFoundException("Receiver not found"));

        // check if connection already exists (in both directions)
        Connection existing = connectionRepository
                .findByUserAndConnectedUser(sender, receiver)
                .orElse(connectionRepository.findByUserAndConnectedUser(receiver, sender).orElse(null));

        if (existing != null) {
            if (existing.getConnectionType() == ConnectionStatus.PENDING) {
                throw new RuntimeException("A pending connection request already exists between these users");
            }
            if (existing.getConnectionType() == ConnectionStatus.ACCEPTED) {
                throw new RuntimeException("You are already connected with this user");
            }
            if (existing.getConnectionType() == ConnectionStatus.REJECTED) {
                // ✅ allow resending: delete old rejected request
                connectionRepository.delete(existing);
            }
        }

        // create new connection request
        Connection connection = Connection.builder()
                .user(sender)
                .connectedUser(receiver)
                .connectionType(ConnectionStatus.PENDING)
                .build();

        Connection saved = connectionRepository.save(connection);

        // notify receiver
        Notification notification = Notification.builder()
                .user(receiver)
                .message(sender.getName() + " has sent you a connection request")
                .type(NotificationType.CONNECTION_REQUEST)
                .read(false)
                .createdAt(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);

        return ConnectionResponseBean.builder()
                .id(saved.getId())
                .connectionType(saved.getConnectionType())
                .userId(sender.getId())
                .userName(sender.getName())
                .connectedUserId(receiver.getId())
                .connectedUserName(receiver.getName())
                .build();
    }


    @Transactional
    @Override
    public ConnectionResponseBean acceptConnectionRequest(UUID connectionId, String token) {
        User loggedIn = getLoggedInUser(token);
        Connection connection = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new RuntimeException("Connection not found"));

        // only receiver can accept
        if (!connection.getConnectedUser().getId().equals(loggedIn.getId())) {
            throw new RuntimeException("You are not authorized to accept this request");
        }

        connection.setConnectionType(ConnectionStatus.ACCEPTED);
        connectionRepository.save(connection);

        Notification notification = Notification.builder()
                .user(connection.getUser())
                .message(loggedIn.getName() + " accepted your connection request")
                .type(NotificationType.CONNECTION_ACCEPTED)
                .read(false)
                .createdAt(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);

        return ConnectionResponseBean.builder()
                .id(connection.getId())
                .connectionType(ConnectionStatus.ACCEPTED)
                .userId(connection.getUser().getId())
                .userName(connection.getUser().getName())
                .connectedUserId(loggedIn.getId())
                .connectedUserName(loggedIn.getName())
                .build();
    }

    @Transactional
    @Override
    public ConnectionResponseBean rejectConnectionRequest(UUID connectionId, String token) {
        User loggedIn = getLoggedInUser(token);
        Connection connection = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new RuntimeException("Connection not found"));

        // only receiver can reject
        if (!connection.getConnectedUser().getId().equals(loggedIn.getId())) {
            throw new RuntimeException("You are not authorized to reject this request");
        }

        connection.setConnectionType(ConnectionStatus.REJECTED);
        connectionRepository.save(connection);

//        Notification notification = Notification.builder()
//                .user(connection.getUser())
//                .message(loggedIn.getName() + " rejected your connection request")
//                .type(NotificationType.CONNECTION_REJECTED)
//                .read(false)
//                .createdAt(LocalDateTime.now())
//                .build();
//        notificationRepository.save(notification);

        return ConnectionResponseBean.builder()
                .id(connection.getId())
                .connectionType(ConnectionStatus.REJECTED)
                .userId(connection.getUser().getId())
                .userName(connection.getUser().getName())
                .connectedUserId(loggedIn.getId())
                .connectedUserName(loggedIn.getName())
                .build();
    }

    @Transactional
    @Override
    public Page<ConnectionResponseBean> getConnectionsByStatus(String status, String token, Pageable pageable) {
        User loggedIn = getLoggedInUser(token);

        Page<Connection> connections;

        if (status != null && !status.isBlank()) {
            // Convert string to Enum
            ConnectionStatus filterStatus;
            try {
                filterStatus = ConnectionStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new UserNotFoundException("Invalid connection status: " + status);
            }

            // Fetch connections where logged-in user is sender or receiver with given status
            Page<Connection> sentConnections =
                    connectionRepository.findByUserIdAndConnectionType(loggedIn.getId(), filterStatus, pageable);

            Page<Connection> receivedConnections =
                    connectionRepository.findByConnectedUserIdAndConnectionType(loggedIn.getId(), filterStatus, pageable);

            // Merge sender + receiver results
            connections = new PageImpl<>(
                    Stream.concat(sentConnections.getContent().stream(), receivedConnections.getContent().stream())
                            .collect(Collectors.toList()),
                    pageable,
                    sentConnections.getTotalElements() + receivedConnections.getTotalElements()
            );

            if (connections.isEmpty()) {
                throw new UserNotFoundException("No connections found with status: " + filterStatus);
            }

        } else {
            // If no status → fetch all
            connections = connectionRepository.findByUserIdOrConnectedUserId(
                    loggedIn.getId(), loggedIn.getId(), pageable);

            if (connections.isEmpty()) {
                throw new UserNotFoundException("No connections found for the logged-in user.");
            }
        }

        // Convert entity → response
        return connections.map(conn -> ConnectionResponseBean.builder()
                .id(conn.getId())
                .connectionType(conn.getConnectionType())
                .userId(conn.getUser().getId())
                .userName(conn.getUser().getName())
                .connectedUserId(conn.getConnectedUser().getId())
                .connectedUserName(conn.getConnectedUser().getName())
                .build());
    }


    @Transactional
    @Override
    public List<UserResponseBean> getAcceptedConnections(UUID userId) {
        List<Connection> sentConnections =
                connectionRepository.findByUserIdAndConnectionType(userId, ConnectionStatus.ACCEPTED);

        List<Connection> receivedConnections =
                connectionRepository.findByConnectedUserIdAndConnectionType(userId, ConnectionStatus.ACCEPTED);

        // Merge sender + receiver
        return Stream.concat(sentConnections.stream(), receivedConnections.stream())
                .map(conn -> {
                    User connectedUser = conn.getUser().getId().equals(userId)
                            ? conn.getConnectedUser()
                            : conn.getUser();
                    UserResponseBean bean = new UserResponseBean();
                    bean.setId(connectedUser.getId());
                    bean.setName(connectedUser.getName());
                    bean.setEmail(connectedUser.getEmail());
                    return bean;

                })
                .collect(Collectors.toList());
    }



    @Transactional
    @Override
    public Map<String, Object> deleteConnection(UUID connectionId, String token) {
        User loggedIn = getLoggedInUser(token);
        Connection connection = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new RuntimeException("Connection not found"));

        // only participants can delete
        if (!connection.getUser().getId().equals(loggedIn.getId()) &&
                !connection.getConnectedUser().getId().equals(loggedIn.getId())) {
            throw new RuntimeException("You cannot delete this connection");
        }

        connectionRepository.delete(connection);

        Map<String, Object> map = new HashMap<>();
        map.put("connectionId", connection.getId());
        map.put("message", "Connection deleted successfully");
        return map;
    }


}
