package org.example.share_persistence.Repository;


import org.example.share_persistence.Entity.Notification;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Enum.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    List<Notification> findByUserAndTypeIn(User user, List<NotificationType> types);
}
