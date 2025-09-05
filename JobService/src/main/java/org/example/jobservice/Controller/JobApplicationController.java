package org.example.jobservice.Controller;


import lombok.RequiredArgsConstructor;

import org.example.jobservice.Service.JobApplicationService;
import org.example.share_persistence.RequestBean.JobApplicationRequestBean;
import org.example.share_persistence.ResponseBean.JobApplicationResponseBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/jobapplications")
@RequiredArgsConstructor
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;

    // Apply (multipart): application JSON + resume file
    @PostMapping(value = "/apply", consumes = {"multipart/form-data"})
    public EntityModel<JobApplicationResponseBean> apply(
            @RequestPart("application") JobApplicationRequestBean request,
            @RequestPart("resume") MultipartFile resumeFile,
            @RequestHeader("Authorization") String token) {
        return jobApplicationService.apply(request, resumeFile, token);
    }

    // Poster-only: list applications for a specific job
    @GetMapping("/job/{jobId}")
    public Page<EntityModel<JobApplicationResponseBean>> getApplicationsByJobId(
            @PathVariable UUID jobId,
            Pageable pageable,
            @RequestHeader("Authorization") String token) {
        return jobApplicationService.getApplicationsForJob(jobId, pageable, token);
    }

    // Applicant: list own applications
    @GetMapping("/me")
    public Page<EntityModel<JobApplicationResponseBean>> getMyApplications(
            Pageable pageable,
            @RequestHeader("Authorization") String token) {
        return jobApplicationService.getMyApplications(pageable, token);
    }

    // Get one (poster or applicant)
    @GetMapping("/{id}")
    public EntityModel<JobApplicationResponseBean> getJobApplicationById(
            @PathVariable UUID id,
            @RequestHeader("Authorization") String token) {
        return jobApplicationService.getById(id, token);
    }

    // Poster-only: update status (ACCEPTED or REJECTED)
    @PatchMapping("/{applicationId}/status")
    public EntityModel<JobApplicationResponseBean> updateStatus(
            @PathVariable UUID applicationId,
            @RequestParam String status,
            @RequestHeader("Authorization") String token) {
        return jobApplicationService.updateStatus(applicationId, status, token);
    }

    // Applicant-only: update own application (replace resume)
    @PatchMapping(value = "/{applicationId}", consumes = {"multipart/form-data"})
    public EntityModel<JobApplicationResponseBean> updateOwnApplication(
            @PathVariable UUID applicationId,
            @RequestPart(value = "resume", required = false) MultipartFile resumeFile,
            @RequestHeader("Authorization") String token) {
        return jobApplicationService.updateOwn(applicationId, resumeFile, token);
    }

    // Applicant-only: delete own application
    @DeleteMapping("/{id}")
    public Map<String,Object> deleteJobApplication(
            @PathVariable UUID id,
            @RequestHeader("Authorization") String token) {
        return jobApplicationService.deleteOwn(id, token);
    }

    // Download resume (poster or applicant)
    @GetMapping("/{id}/resume")
    public ResponseEntity<ByteArrayResource> downloadResume(
            @PathVariable UUID id,
            @RequestHeader("Authorization") String token) {
        return jobApplicationService.downloadResume(id, token);
    }

}
