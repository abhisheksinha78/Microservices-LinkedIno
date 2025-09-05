package org.example.share_persistence.Repository;


import org.example.share_persistence.Entity.Connection;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Enum.ConnectionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface connectionRepository extends JpaRepository<Connection, UUID> {
//    List<Connection> findByUser(User user);
    boolean existsByUserAndConnectedUser(User user, User connectedUser);

    // Connections where user is the sender
    @Query("SELECT c.connectedUser FROM Connection c WHERE c.user.id = :userId")
    List<User> findConnectedUsersByUserId(@Param("userId") UUID userId);

    // Connections where user is the receiver
    @Query("SELECT c.user FROM Connection c WHERE c.connectedUser.id = :userId")
    List<User> findConnectedUsersByConnectedUserId(@Param("userId") UUID userId);

    // users bidirectionally
    default List<User> findConnectedUsersBidirectional(UUID userId) {
        List<User> list1 = findConnectedUsersByUserId(userId);
        List<User> list2 = findConnectedUsersByConnectedUserId(userId);
        Set<User> allUsers = new HashSet<>();
        if (list1 != null) allUsers.addAll(list1);
        if (list2 != null) allUsers.addAll(list2);
        return new ArrayList<>(allUsers);
    }

    List<Connection> findByUser(User user);

    Page<Connection> findByUserIdAndConnectionType(UUID userId, ConnectionStatus status, Pageable pageable);

    Page<Connection> findByConnectedUserIdAndConnectionType(UUID connectedUserId, ConnectionStatus status, Pageable pageable);

    Page<Connection> findByUserIdOrConnectedUserId(UUID id, UUID id1, Pageable pageable);

    // Fetch accepted connections where user is sender
    List<Connection> findByUserIdAndConnectionType(UUID userId, ConnectionStatus status);

    // Fetch accepted connections where user is receiver
    List<Connection> findByConnectedUserIdAndConnectionType(UUID connectedUserId, ConnectionStatus status);


    Optional<Connection> findByUserAndConnectedUser(User sender, User receiver);
}
