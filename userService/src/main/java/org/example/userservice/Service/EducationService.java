
package org.example.userservice.Service;

import org.example.share_persistence.RequestBean.EducationRequestBean;
import org.example.share_persistence.ResponseBean.EducationResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public interface EducationService {
    Map<String,Object> addEducation(UUID userId, EducationRequestBean request);
    Page<EducationResponseBean> getEducationsByUser(UUID userId, Pageable pageable);
    EducationResponseBean getEducationById(UUID userId, UUID educationId);
    EducationResponseBean updateEducation(UUID userId, UUID educationId, EducationRequestBean request);
    Map<String,Object> deleteEducation(UUID userId, UUID educationId);
}

