package org.example.share_persistence.Repository;


import org.example.share_persistence.Entity.Education;
import org.example.share_persistence.Entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EducationRepository extends JpaRepository<Education, UUID> {
    Page<Education> findByUser(User user, Pageable pageable);
}
