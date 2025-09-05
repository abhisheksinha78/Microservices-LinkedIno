package org.example.share_persistence.Repository;

import org.example.share_persistence.Entity.UserAuthentication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAuthenticationRepository extends JpaRepository<UserAuthentication, String> {
    Optional<UserAuthentication> findByUsername(String username);

    Optional<UserAuthentication> findByEmail(String email);

    boolean existsByUsername(String username);

}
