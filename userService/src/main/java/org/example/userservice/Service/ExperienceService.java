
package org.example.userservice.Service;



import org.example.share_persistence.Entity.User;
import org.example.share_persistence.RequestBean.ExperienceRequestBean;
import org.example.share_persistence.ResponseBean.ExperienceResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public interface ExperienceService {
    // get logged-in user from JWT
    User getLoggedInUser(String token);

    ExperienceResponseBean addExperience(String token, ExperienceRequestBean requestBean);
    ExperienceResponseBean updateExperience(String token,UUID expId, ExperienceRequestBean requestBean);
    Map<String,Object> deleteExperience(String token);
    ExperienceResponseBean getExperienceById(UUID id);
    Page<ExperienceResponseBean> getExperiencesByUserId(UUID userId, Pageable pageable);
}

