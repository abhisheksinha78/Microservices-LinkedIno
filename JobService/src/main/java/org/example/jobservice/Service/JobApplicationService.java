package org.example.jobservice.Service;



import org.example.share_persistence.RequestBean.JobApplicationRequestBean;
import org.example.share_persistence.ResponseBean.JobApplicationResponseBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

public interface JobApplicationService {


    // Apply (logged-in only)
    EntityModel<JobApplicationResponseBean> apply(JobApplicationRequestBean data, MultipartFile resumeFile, String token);

    // Poster-only: list applications for a job
    Page<EntityModel<JobApplicationResponseBean>> getApplicationsForJob(UUID jobId, Pageable pageable, String token);

    // Applicant: list own applications
    Page<EntityModel<JobApplicationResponseBean>> getMyApplications(Pageable pageable, String token);

    // Get one (applicant or poster can see)
    EntityModel<JobApplicationResponseBean> getById(UUID applicationId, String token);

    // Poster-only: update status (ACCEPTED/REJECTED)
    EntityModel<JobApplicationResponseBean> updateStatus(UUID applicationId, String status, String token);

    // Applicant-only: update own application (replace resume)
    EntityModel<JobApplicationResponseBean> updateOwn(UUID applicationId, MultipartFile resumeFile, String token);

    // Applicant-only: delete own application
    Map<String,Object> deleteOwn(UUID applicationId, String token);

    // Poster or Applicant: download resume
    ResponseEntity<ByteArrayResource> downloadResume(UUID applicationId, String token);



    // -------- helper DTO you can place as a static inner class or separate file ----------
    class JobApplicationRequestData {
        public UUID jobId;
        public String coverLetter; // optional
    }
}



