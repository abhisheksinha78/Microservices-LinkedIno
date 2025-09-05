package org.example.share_persistence.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Experience {

    @Id
    @GeneratedValue
    private UUID id;

    private String title;
    private String companyName;
    private String location;
    private String years;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean currentlyWorking; // true if still working

    @Column(length = 2000)
    private String description;    // job responsibilities

    // Many experiences can belong to one user
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;
}