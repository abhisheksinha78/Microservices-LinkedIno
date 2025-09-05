package org.example.jobservice.Service;


import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.jobservice.Assambler.JobModelAssembler;
import org.example.share_persistence.AuthDetails.JwtService;
import org.example.share_persistence.Entity.UserAuthentication;
import org.example.share_persistence.Repository.UserAuthenticationRepository;
import org.example.share_persistence.Entity.*;
import org.example.share_persistence.Enum.NotificationType;
import org.example.share_persistence.Exception.UserNotFoundException;
import org.example.share_persistence.Repository.*;
import org.example.share_persistence.RequestBean.JobRequestBean;
import org.example.share_persistence.RequestBean.SkillRequestBean;
import org.example.share_persistence.ResponseBean.JobResponseBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class jobpostImpl implements jobpostService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final NotificationRepository notificationRepository;
    private final connectionRepository connectionRepository;
    private final EntityManager entityManager;
    private final JobModelAssembler assembler;
    private final JwtService jwtService;
    private final UserAuthenticationRepository userAuthRepository;

    // ===== Helper to get logged-in user =====
    private User getLoggedInUser(String token) {
        String jwt = token.replace("Bearer ", "");
        String username = jwtService.extractUsername(jwt);

        UserAuthentication auth = userAuthRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Logged-in user not found"));

        return auth.getUser();
    }

    @Override
    @Transactional
    public Map<String, Object> postJob(String token, JobRequestBean jobRequest) {
        User user = getLoggedInUser(token);

        List<Skill> skills = new ArrayList<>();
        if (jobRequest.getRequiredSkills() != null) {
            for (SkillRequestBean skillBean : jobRequest.getRequiredSkills()) {
                Skill skill = skillRepository.findByName(skillBean.getName())
                        .orElseGet(() -> skillRepository.save(Skill.builder().name(skillBean.getName()).build()));
                skills.add(skill);
            }
        }

        Job job = Job.builder()
                .title(jobRequest.getTitle())
                .description(jobRequest.getDescription())
                .location(jobRequest.getLocation())
                .companyName(jobRequest.getCompanyName())
                .jobType(jobRequest.getJobType())
                .minSalary(jobRequest.getMinSalary())
                .maxSalary(jobRequest.getMaxSalary())
                .industry(jobRequest.getIndustry())
                .workMode(jobRequest.getWorkMode())
                .postedAt(LocalDateTime.now())
                .postedBy(user)
                .requiredSkills(skills)
                .build();

        setExperience(job, jobRequest.getExperience());


        Job savedJob = jobRepository.save(job);

        // Notify connections
        List<Connection> connections = connectionRepository.findByUser(user);
        List<Notification> notifications = new ArrayList<>();
        for (Connection c : connections) {
            notifications.add(Notification.builder()
                    .user(c.getConnectedUser())
                    .message(user.getName() + " posted a new job: " + job.getTitle())
                    .type(NotificationType.POST)
                    .read(false)
                    .createdAt(LocalDateTime.now())
                    .build());
        }
        notificationRepository.saveAll(notifications);

        Map<String,Object> response = new HashMap<>();
        response.put("message", "Job posted successfully");
        response.put("jobId", savedJob.getId());
        return response;
    }

    @Override
    public PageImpl<EntityModel<JobResponseBean>> getAllJobs(String token, Pageable pageable) {
        PageImpl<Job> jobPage = new PageImpl<>(jobRepository.findAll(pageable).getContent(), pageable, jobRepository.count());
        List<EntityModel<JobResponseBean>> content = jobPage.getContent().stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return new PageImpl<>(content, pageable, jobPage.getTotalElements());
    }

    @Override
    public PageImpl<EntityModel<JobResponseBean>> filterJobs(String token, String title, String companyName, String skill,
                                                             String experience, String location, String jobType, Double minSalary,
                                                             Double maxSalary, String industry, String workMode,
                                                             String postedWithin, Pageable pageable) {

        // ===== Validate Inputs =====
        InputValidator.validateJobTitle(title);
        InputValidator.validateCompanyName(companyName);
        InputValidator.validateJobSkill(skill);
        InputValidator.validateJobExperience(experience);
        InputValidator.validateJobLocation(location);
        InputValidator.validateJobType(jobType);
        InputValidator.validateSalary(minSalary);
        InputValidator.validateSalary(maxSalary);
        InputValidator.validateIndustry(industry);
        InputValidator.validateWorkMode(workMode);
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Job> cq = cb.createQuery(Job.class);
        Root<Job> jobRoot = cq.from(Job.class);
        Join<Job, Skill> skillJoin = jobRoot.join("requiredSkills", JoinType.LEFT);

        List<Predicate> predicates = new ArrayList<>();

        if (title != null) predicates.add(cb.like(cb.lower(jobRoot.get("title")), "%" + title.toLowerCase() + "%"));
        if (companyName != null) predicates.add(cb.like(cb.lower(jobRoot.get("companyName")), "%" + companyName.toLowerCase() + "%"));
        if (skill != null) predicates.add(cb.like(cb.lower(skillJoin.get("name")), "%" + skill.toLowerCase() + "%"));

        //  experience filte
        if (experience != null) {
            try {
                if (experience.contains("-")) {
                    String[] parts = experience.split("-");
                    int expMin = Integer.parseInt(parts[0].trim());
                    int expMax = Integer.parseInt(parts[1].replaceAll("\\D+", "").trim());

                    predicates.add(cb.greaterThanOrEqualTo(jobRoot.get("maxExperience"), expMin));
                    predicates.add(cb.lessThanOrEqualTo(jobRoot.get("minExperience"), expMax));
                } else {
                    int exp = Integer.parseInt(experience.replaceAll("\\D+", "").trim());
                    predicates.add(cb.lessThanOrEqualTo(jobRoot.get("minExperience"), exp));
                    predicates.add(cb.greaterThanOrEqualTo(jobRoot.get("maxExperience"), exp));
                }
            } catch (Exception e) {
                System.out.println("⚠️ Invalid experience format: " + experience);
            }
        }

        if (location != null) predicates.add(cb.like(cb.lower(jobRoot.get("location")), "%" + location.toLowerCase() + "%"));
        if (jobType != null) predicates.add(cb.equal(cb.lower(jobRoot.get("jobType")), jobType.toLowerCase()));
        if (minSalary != null) predicates.add(cb.ge(jobRoot.get("minSalary"), minSalary));
        if (maxSalary != null) predicates.add(cb.le(jobRoot.get("maxSalary"), maxSalary));
        if (industry != null) predicates.add(cb.like(cb.lower(jobRoot.get("industry")), "%" + industry.toLowerCase() + "%"));
        if (workMode != null) predicates.add(cb.equal(cb.lower(jobRoot.get("workMode")), workMode.toLowerCase()));
        if (postedWithin != null) {
            LocalDateTime from = switch (postedWithin) {
                case "24h" -> LocalDateTime.now().minusHours(24);
                case "7d" -> LocalDateTime.now().minusDays(7);
                case "30d" -> LocalDateTime.now().minusDays(30);
                default -> LocalDateTime.MIN;
            };
            predicates.add(cb.greaterThanOrEqualTo(jobRoot.get("postedAt"), from));
        }

        cq.select(jobRoot).distinct(true).where(predicates.toArray(new Predicate[0])).orderBy(cb.desc(jobRoot.get("postedAt")));
        TypedQuery<Job> query = entityManager.createQuery(cq);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        List<EntityModel<JobResponseBean>> content = query.getResultList().stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());

        return new PageImpl<>(content, pageable, content.size());
    }



    private void setExperience(Job job, String experience) {
        if (experience != null && !experience.isBlank()) {
            if (experience.contains("-")) {
                String[] parts = experience.split("-");
                job.setMinExperience(Integer.parseInt(parts[0].trim()));
                job.setMaxExperience(Integer.parseInt(parts[1].replaceAll("\\D+","").trim()));
            } else {
                int exp = Integer.parseInt(experience.replaceAll("\\D+", "").trim());
                job.setMinExperience(exp);
                job.setMaxExperience(exp);
            }
        }
    }


    @Override
    @Transactional
    public JobResponseBean updateJob(String token, UUID jobId, JobRequestBean jobRequest) {
        User user = getLoggedInUser(token);
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!job.getPostedBy().getId().equals(user.getId()))
            throw new RuntimeException("You can only update your own job posts");

        // Update all fields
        job.setTitle(jobRequest.getTitle());
        job.setDescription(jobRequest.getDescription());
        job.setLocation(jobRequest.getLocation());
        job.setCompanyName(jobRequest.getCompanyName());
        job.setJobType(jobRequest.getJobType());
        job.setMinSalary(jobRequest.getMinSalary());
        job.setMaxSalary(jobRequest.getMaxSalary());
        job.setIndustry(jobRequest.getIndustry());
        job.setWorkMode(jobRequest.getWorkMode());

        if (jobRequest.getRequiredSkills() != null) {
            List<Skill> skills = jobRequest.getRequiredSkills().stream()
                    .map(s -> skillRepository.findByName(s.getName())
                            .orElseGet(() -> skillRepository.save(
                                    Skill.builder()
                                            .name(s.getName())
                                            .build()
                            )))
                    .collect(Collectors.toList());
            job.setRequiredSkills(skills);
        }
        setExperience(job, jobRequest.getExperience());


        return assembler.toModel(jobRepository.save(job)).getContent();
    }

    @Override
    @Transactional
    public JobResponseBean partiallyUpdateJob(String token, UUID jobId, JobRequestBean jobRequest) {
        User user = getLoggedInUser(token);
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));

        if (!job.getPostedBy().getId().equals(user.getId()))
            throw new RuntimeException("You can only update your own job posts");

        if (jobRequest.getTitle() != null) job.setTitle(jobRequest.getTitle());
        if (jobRequest.getDescription() != null) job.setDescription(jobRequest.getDescription());
        if (jobRequest.getExperience() != null) setExperience(job, jobRequest.getExperience());
        if (jobRequest.getLocation() != null) job.setLocation(jobRequest.getLocation());
        if (jobRequest.getCompanyName() != null) job.setCompanyName(jobRequest.getCompanyName());
        if (jobRequest.getJobType() != null) job.setJobType(jobRequest.getJobType());
        if (jobRequest.getMinSalary() != null) job.setMinSalary(jobRequest.getMinSalary());
        if (jobRequest.getMaxSalary() != null) job.setMaxSalary(jobRequest.getMaxSalary());
        if (jobRequest.getIndustry() != null) job.setIndustry(jobRequest.getIndustry());
        if (jobRequest.getWorkMode() != null) job.setWorkMode(jobRequest.getWorkMode());

        if (jobRequest.getRequiredSkills() != null) {
            List<Skill> skills = jobRequest.getRequiredSkills().stream()
                    .map(s -> skillRepository.findByName(s.getName())
                            .orElseGet(() -> skillRepository.save(
                                    Skill.builder()
                                            .name(s.getName())
                                            .build()
                            )))
                    .collect(Collectors.toList());
            job.setRequiredSkills(skills);
        }


        return assembler.toModel(jobRepository.save(job)).getContent();
    }

    @Override
    @Transactional
    public Map<String, Object> deleteJob(String token, UUID jobId) {
        User user = getLoggedInUser(token);
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));

        if (!job.getPostedBy().getId().equals(user.getId()))
            throw new RuntimeException("You can only delete your own job posts");

        jobRepository.delete(job);
        return Map.of("message", "Job deleted successfully");
    }

}
