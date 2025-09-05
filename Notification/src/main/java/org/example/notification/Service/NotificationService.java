package org.example.notification.Service;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.example.share_persistence.AuthDetails.JwtService;
import org.example.share_persistence.Entity.Notification;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Entity.UserAuthentication;
import org.example.share_persistence.Enum.NotificationType;
import org.example.share_persistence.Exception.UserNotFoundException;
import org.example.share_persistence.Repository.NotificationRepository;
import org.example.share_persistence.Repository.UserAuthenticationRepository;
import org.example.share_persistence.Repository.UserRepository;
import org.example.share_persistence.RequestBean.NotificationRequestBean;
import org.example.share_persistence.ResponseBean.NotificationResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final UserAuthenticationRepository userAuthenticationRepository;

    public User getLoggedInUser(String token) {
        String jwt = token.replace("Bearer ", "");
        String username = jwtService.extractUsername(jwt);

        UserAuthentication auth = userAuthenticationRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Logged-in user not found"));

        return auth.getUser();
    }

    @Transactional
    public Page<NotificationResponseBean> getNotificationsForLoggedInUser(
            String token, List<NotificationType> types, Pageable pageable) {

        User user = getLoggedInUser(token);

        if (types == null || types.isEmpty()) {
            types = List.of(NotificationType.values());
        }

        List<Notification> allNotifications = notificationRepository.findByUserAndTypeIn(user, types);
        allNotifications.sort(Comparator.comparing(Notification::getCreatedAt).reversed());

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), allNotifications.size());
        List<NotificationResponseBean> pageContent = allNotifications.subList(start, end).stream()
                .map(n -> NotificationResponseBean.builder()
                        .id(n.getId())
                        .message(n.getMessage())
                        .read(n.isRead())
                        .createdAt(n.getCreatedAt())
                        .userName(n.getUser().getName())
                        .notificationType(n.getType())
                        .build())
                .toList();

        return new PageImpl<>(pageContent, pageable, allNotifications.size());
    }

    @Transactional
    public NotificationResponseBean createNotification(String token, NotificationRequestBean requestBean) {
        User user = getLoggedInUser(token);

        Notification notification = Notification.builder()
                .message(requestBean.getMessage())
                .read(requestBean.isRead())
                .createdAt(requestBean.getCreatedAt())
                .type(NotificationType.valueOf(requestBean.getUserName().toUpperCase())) // adjust as needed
                .user(user)
                .build();

        Notification saved = notificationRepository.save(notification);

        return NotificationResponseBean.builder()
                .id(saved.getId())
                .message(saved.getMessage())
                .read(saved.isRead())
                .createdAt(saved.getCreatedAt())
                .userName(saved.getUser().getName())
                .notificationType(saved.getType())
                .build();
    }

    @Transactional
    public Map<String, Object> deleteNotification(String token, UUID notificationId) {
        User user = getLoggedInUser(token);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot delete this notification");
        }

        notificationRepository.delete(notification);

        return Map.of("message", "Notification deleted successfully");
    }

    @Transactional
    public NotificationResponseBean markAsRead(String token, UUID notificationId) {
        User user = getLoggedInUser(token);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot update this notification");
        }

        notification.setRead(true);
        notificationRepository.save(notification);

        return NotificationResponseBean.builder()
                .id(notification.getId())
                .message(notification.getMessage())
                .read(notification.isRead())
                .createdAt(notification.getCreatedAt())
                .userName(notification.getUser().getName())
                .notificationType(notification.getType())
                .build();
    }
}
