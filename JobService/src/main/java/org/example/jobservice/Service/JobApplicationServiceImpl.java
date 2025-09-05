package org.example.jobservice.Service;


import lombok.RequiredArgsConstructor;
import org.example.jobservice.Assambler.JobApplicationModelAssembler;
import org.example.share_persistence.AuthDetails.JwtService;
import org.example.share_persistence.Entity.UserAuthentication;
import org.example.share_persistence.Repository.UserAuthenticationRepository;
import org.example.share_persistence.Entity.Job;
import org.example.share_persistence.Entity.JobApplication;
import org.example.share_persistence.Entity.Notification;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Enum.JobApplicationStatus;
import org.example.share_persistence.Enum.NotificationType;
import org.example.share_persistence.Exception.UserNotFoundException;
import org.example.share_persistence.Repository.JobApplicationRepository;
import org.example.share_persistence.Repository.JobRepository;
import org.example.share_persistence.Repository.NotificationRepository;
import org.example.share_persistence.Repository.UserRepository;
import org.example.share_persistence.RequestBean.JobApplicationRequestBean;
import org.example.share_persistence.ResponseBean.JobApplicationResponseBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class JobApplicationServiceImpl implements JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final NotificationRepository notificationRepository;
    private final JobApplicationModelAssembler assembler;


    private final JwtService jwtService;
    private final UserAuthenticationRepository userAuthRepository;

    private User getLoggedInUser(String token) {
        String jwt = token.replace("Bearer ", "");
        String username = jwtService.extractUsername(jwt);
        UserAuthentication auth = userAuthRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Logged-in user not found"));
        return auth.getUser();
    }

    @Override
    public EntityModel<JobApplicationResponseBean> apply(JobApplicationRequestBean data, MultipartFile resumeFile, String token) {
        User user = getLoggedInUser(token);

        Job job = jobRepository.findById(data.getJobId())
                .orElseThrow(() -> new UserNotFoundException("Job not found"));

        if (job.getPostedBy() != null && job.getPostedBy().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot apply to your own job posting");
        }

        boolean alreadyApplied = jobApplicationRepository.existsByJobAndUser(job, user);
        if (alreadyApplied) {
            throw new RuntimeException("You have already applied for this job");
        }

        if (resumeFile == null || resumeFile.isEmpty()) {
            throw new RuntimeException("Resume is required");
        }

        JobApplication application = new JobApplication();
        application.setStatus(JobApplicationStatus.PENDING);
        application.setJob(job);
        application.setUser(user);
        try {
            application.setResume(resumeFile.getBytes());
            application.setResumeFileName(resumeFile.getOriginalFilename());
        } catch (IOException e) {
            throw new RuntimeException("Failed to read resume file", e);
        }

        JobApplication saved = jobApplicationRepository.save(application);

        // notify job owner
        if (job.getPostedBy() != null) {
            Notification notification = Notification.builder()
                    .user(job.getPostedBy())
                    .message(user.getName() + " applied for your job: " + job.getTitle())
                    .type(NotificationType.JOB_APPLICATION)
                    .read(false)
                    .createdAt(LocalDateTime.now())
                    .build();
            notificationRepository.save(notification);
        }

        return assembler.toModel(saved);
    }

    @Override
    public Page<EntityModel<JobApplicationResponseBean>> getApplicationsForJob(UUID jobId, Pageable pageable, String token) {
        User requester = getLoggedInUser(token);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (job.getPostedBy() == null || !job.getPostedBy().getId().equals(requester.getId())) {
            throw new RuntimeException("Only the job poster can view applications");
        }

        return jobApplicationRepository.findByJobId(jobId, pageable)
                .map(assembler::toModel);
    }

    @Override
    public Page<EntityModel<JobApplicationResponseBean>> getMyApplications(Pageable pageable, String token) {
        User me = getLoggedInUser(token);
        return jobApplicationRepository.findByUserId(me.getId(), pageable)
                .map(assembler::toModel);
    }

    @Override
    public EntityModel<JobApplicationResponseBean> getById(UUID applicationId, String token) {
        User requester = getLoggedInUser(token);

        JobApplication app = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Job Application not found"));

        boolean isApplicant = app.getUser() != null && app.getUser().getId().equals(requester.getId());
        boolean isPoster = app.getJob() != null && app.getJob().getPostedBy() != null &&
                app.getJob().getPostedBy().getId().equals(requester.getId());

        if (!isApplicant && !isPoster) {
            throw new RuntimeException("Not authorized to view this application");
        }

        return assembler.toModel(app);
    }

    @Override
    public EntityModel<JobApplicationResponseBean> updateStatus(UUID applicationId, String status, String token) {
        User requester = getLoggedInUser(token);

        JobApplication application = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Job Application not found"));

        if (application.getJob() == null || application.getJob().getPostedBy() == null ||
                !application.getJob().getPostedBy().getId().equals(requester.getId())) {
            throw new RuntimeException("Only the job owner can update application status");
        }

        JobApplicationStatus newStatus = JobApplicationStatus.valueOf(status.toUpperCase());
        application.setStatus(newStatus);
        jobApplicationRepository.save(application);

        // notify applicant
        Notification notification = Notification.builder()
                .user(application.getUser())
                .message("Your application for job '" + application.getJob().getTitle() + "' has been " + newStatus)
                .type(NotificationType.JOB_STATUS_UPDATE)
                .createdAt(LocalDateTime.now())
                .read(false)
                .build();
        notificationRepository.save(notification);

        return assembler.toModel(application);
    }

    @Override
    public EntityModel<JobApplicationResponseBean> updateOwn(UUID applicationId, MultipartFile resumeFile, String token) {
        User me = getLoggedInUser(token);

        JobApplication application = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Job Application not found"));

        if (application.getUser() == null || !application.getUser().getId().equals(me.getId())) {
            throw new RuntimeException("You can update only your own application");
        }

        if (resumeFile != null && !resumeFile.isEmpty()) {
            try {
                application.setResume(resumeFile.getBytes());
                application.setResumeFileName(resumeFile.getOriginalFilename());
            } catch (IOException e) {
                throw new RuntimeException("Failed to read resume file", e);
            }
        }

        JobApplication saved = jobApplicationRepository.save(application);
        return assembler.toModel(saved);
    }

    @Override
    public Map<String, Object> deleteOwn(UUID applicationId, String token) {
        User me = getLoggedInUser(token);

        JobApplication application = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Job Application not found"));

        if (application.getUser() == null || !application.getUser().getId().equals(me.getId())) {
            throw new RuntimeException("You can delete only your own application");
        }

        jobApplicationRepository.delete(application);
        return Map.of("message", "Application deleted");
    }
    @Override
    public ResponseEntity<ByteArrayResource> downloadResume(UUID applicationId, String token) {
        User user = getLoggedInUser(token);

        JobApplication jobApplication = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Job application not found"));

        if (jobApplication.getResume() == null) {
            throw new RuntimeException("Resume not found");
        }

        byte[] resumeData = jobApplication.getResume();

        ByteArrayResource resource = new ByteArrayResource(resumeData);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=resume.pdf")
                .contentLength(resumeData.length)
                .body(resource);
    }



}
