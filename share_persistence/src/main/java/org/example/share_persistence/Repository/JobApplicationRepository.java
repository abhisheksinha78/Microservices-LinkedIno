package org.example.share_persistence.Repository;


import org.example.share_persistence.Entity.Job;
import org.example.share_persistence.Entity.JobApplication;
import org.example.share_persistence.Entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, UUID> {
    Page<JobApplication> findByJobId(UUID jobId, Pageable pageable);
    Page<JobApplication> findByUserId(UUID userId, Pageable pageable);

    boolean existsByJobAndUser(Job job, User user);
}
