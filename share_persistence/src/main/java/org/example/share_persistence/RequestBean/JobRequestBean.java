package org.example.share_persistence.RequestBean;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobRequestBean {
    @NotBlank(message = "Job title cannot be blank")
    @Size(min = 3, max = 100, message = "Job title must be between 3 and 100 characters")
    private String title;

    @NotBlank(message = "Job description cannot be blank")
    @Size(min = 10, message = "Job description must be at least 10 characters long")
    private String description;

    @NotBlank(message = "Experience is required")
    private String experience;

    @NotBlank(message = "Location is required")
    private String location;
    @NotNull(message = "companyName is required")
    @NotBlank(message = "companyName is required")
    private String companyName;
    @NotBlank(message = "Job Type is required")
    @NotNull(message = "Job Type is required")
    private String jobType; // Full-time, Part-time, etc.

    @NotNull(message = "min salery is required")
    private Double minSalary;

    @NotNull(message = "max salery is required")
    private Double maxSalary;

    @NotBlank(message = "industry is required")
    @NotNull(message = "industry is required")
    private String industry;
    @NotBlank(message = "work mode is required")
    @NotNull(message = "work mode is required")
    private String workMode; // Remote, Hybrid, Onsite
//    @NotBlank(message = "postedBy is required")
//    @NotNull(message = "postedBy is required")
//    private String postedBy;

    @NotEmpty(message = "At least one skill is required")
    private List<SkillRequestBean> requiredSkills;

}
