package org.example.share_persistence.ResponseBean;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.share_persistence.RequestBean.EducationRequestBean;
import org.example.share_persistence.RequestBean.PostRequestBean;
import org.example.share_persistence.RequestBean.SkillRequestBean;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserSkillResponse {
    private UUID id;
    private String name;
    private String email;
    private List<SkillRequestBean> skills;
    private List<EducationRequestBean> educationList;
    private List<PostRequestBean> posts;
}
