package org.example.share_persistence.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class Skill {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @ManyToMany(mappedBy = "skills")
    @Builder.Default
    private List<User> users= new ArrayList<>();

    @ManyToMany(mappedBy = "requiredSkills")
    @JsonIgnoreProperties("requiredSkills")
    private List<Job> jobs= new ArrayList<>();
}

