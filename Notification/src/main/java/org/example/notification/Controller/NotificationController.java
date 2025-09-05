package org.example.notification.Controller;


import lombok.RequiredArgsConstructor;

import org.example.notification.Service.NotificationService;


import org.example.share_persistence.Enum.NotificationType;
import org.example.share_persistence.RequestBean.NotificationRequestBean;
import org.example.share_persistence.ResponseBean.NotificationResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // Get all notifications for logged-in user
    @GetMapping
    public Page<NotificationResponseBean> getMyNotifications(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) List<NotificationType> types,
            Pageable pageable) {

        return notificationService.getNotificationsForLoggedInUser(token, types, pageable);
    }

    // Create a notification (optional, usually admin or system)
    @PostMapping
    public NotificationResponseBean createNotification(
            @RequestHeader("Authorization") String token,
            @RequestBody NotificationRequestBean requestBean) {

        return notificationService.createNotification(token, requestBean);
    }

    // Delete notification for logged-in user
    @DeleteMapping("/{notificationId}")
    public Map<String, Object> deleteNotification(
            @RequestHeader("Authorization") String token,
            @PathVariable UUID notificationId) {

        return notificationService.deleteNotification(token, notificationId);
    }

    // Mark as read (optional)
    @PutMapping("/{notificationId}/read")
    public NotificationResponseBean markAsRead(
            @RequestHeader("Authorization") String token,
            @PathVariable UUID notificationId) {

        return notificationService.markAsRead(token, notificationId);
    }
}
