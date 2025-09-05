package org.example.share_persistence.ResponseBean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobResponseBean {
    private UUID id;
    private String title;
    private String description;
    private String experience;
    private String location;
    private  String companyName;
    private String jobType;
    private Double minSalary;
    private Double maxSalary;
    private String industry;
    private String workMode;
    private LocalDateTime postedAt;
    private String postedBy;
    private List<SkillResponseBean> requiredSkills;

}
