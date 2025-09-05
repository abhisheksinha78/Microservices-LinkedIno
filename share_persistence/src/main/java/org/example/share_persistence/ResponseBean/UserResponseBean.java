package org.example.share_persistence.ResponseBean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponseBean {
    private UUID id;
    private String name;
    private String email;
    private String profileHeadline;
    private String bio;
    private String location;
    private List<ExperienceResponseBean> experiences;
    private List<SkillResponseBean> skills;
    private List<GroupResponseBean> groups;
    private List<PostResponseBean> posts;
//    private List<MessageResponseBean> sentMessages;
//    private List<MessageResponseBean> receivedMessages;
//    private List<ConnectionResponseBean> connections;
//    private List<NotificationResponseBean> notifications;
//    private List<JobApplicationResponseBean> jobApplications;
    private List<EducationResponseBean> educationList;
}
