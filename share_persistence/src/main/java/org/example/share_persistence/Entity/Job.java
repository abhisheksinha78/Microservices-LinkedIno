package org.example.share_persistence.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String title; // Job title / position
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "posted_by")
    private User postedBy; // Company / poster

    private String location; // City, State, or "Remote"
    private String companyName;

    private String jobType; // Full-time, Part-time, Internship, Contract, Freelance
    private Integer minExperience; // new field
    private Integer maxExperience; // new field
    private Double minSalary; // Minimum salary
    private Double maxSalary; // Maximum salary
    private String industry; // IT, Finance, Healthcare etc.
    private String workMode; // Onsite, Remote, Hybrid

    private LocalDateTime postedAt = LocalDateTime.now();

    @Builder.Default
    @ManyToMany
    @JoinTable(
            name = "job_skill",
            joinColumns = @JoinColumn(name = "job_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    @JsonIgnoreProperties("jobs")
    private List<Skill> requiredSkills = new ArrayList<>();
}


