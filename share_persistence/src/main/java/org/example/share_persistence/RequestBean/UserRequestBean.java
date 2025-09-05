package org.example.share_persistence.RequestBean;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
public class UserRequestBean {
    @NotBlank(message = "Name is required")
    @NotNull(message = "Name is required")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email format is invalid")
    private String email;

    @NotBlank(message = "Profile headline is required")
    @Size(max = 100, message = "Profile headline must not exceed 100 characters")
    private String profileHeadline;

    @NotBlank(message = "Bio is required")
    @Size(max = 500, message = "Bio must not exceed 500 characters")
    private String bio;

    @NotBlank(message = "Location is required")
    @Size(max = 100, message = "Location must not exceed 100 characters")
    private String location;
    private List<ExperienceRequestBean> experiences;
    private List<SkillRequestBean> skills;
    private List<GroupRequestBean> groups;
    private List<PostRequestBean> posts;
    private List<MessageRequestBean> sentMessages;
    private List<MessageRequestBean> receivedMessages;
    private List<ConnectionRequestBean> connections;
    private List<NotificationRequestBean> notifications;
    private List<JobApplicationRequestBean> jobApplications;
    private List<EducationRequestBean> educationList;
}
