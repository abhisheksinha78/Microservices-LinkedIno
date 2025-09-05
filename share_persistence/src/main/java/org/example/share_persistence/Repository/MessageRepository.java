package org.example.share_persistence.Repository;


import org.example.share_persistence.Entity.Message;
import org.example.share_persistence.Entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {


    // Only messages where this user is the receiver
    List<Message> findByReceiverOrderBySentAtDesc(User receiver);


    // Messages sent by this user
//    List<Message> findBySenderOrderBySentAtDesc(User sender);

    // Conversation between two users
    List<Message> findBySenderAndReceiverOrderBySentAtAsc(User sender, User receiver);

    List<Message> findBySenderId(UUID id);

    List<Message> findBySenderIdAndReceiverIdOrReceiverIdAndSenderId(UUID id, UUID id1, UUID id2, UUID id3, Pageable pageable);
}
