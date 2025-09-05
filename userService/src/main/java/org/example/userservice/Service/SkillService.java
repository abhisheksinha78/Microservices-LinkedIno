
package org.example.userservice.Service;

import org.example.share_persistence.Entity.User;
import org.example.share_persistence.RequestBean.SkillRequestBean;
import org.example.share_persistence.ResponseBean.SkillResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public interface SkillService {
    // get logged-in user from JWT
    User getLoggedInUser(String token);
    Map<String,Object> addSkillToUser(String token, SkillRequestBean request);
    Page<SkillResponseBean> getSkillsByUser(String token, Pageable pageable);
    SkillResponseBean getSkillById(String token, UUID skillId);
    SkillResponseBean updateUserSkill(String token, UUID skillId, SkillRequestBean request);
    Map<String, Object>deleteSkillFromUser(String token, UUID skillId);
    Map<String,Object> addMultipleSkillsToUser(String token, List<SkillRequestBean> requests);
}

