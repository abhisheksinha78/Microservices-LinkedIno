package org.example.jobservice.Assambler;


import org.example.jobservice.Controller.JobApplicationController;
import org.example.jobservice.Controller.jobController;
import org.example.share_persistence.Entity.Job;
import org.example.share_persistence.ResponseBean.JobResponseBean;
import org.example.share_persistence.ResponseBean.SkillResponseBean;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class JobModelAssembler implements RepresentationModelAssembler<Job, EntityModel<JobResponseBean>> {

    @Override
    public EntityModel<JobResponseBean> toModel(Job job) {

        // Map requiredSkills properly
        var skills = job.getRequiredSkills() != null
                ? job.getRequiredSkills().stream()
                .map(s -> SkillResponseBean.builder()
                        .name(s.getName())
                        .build())
                .toList()
                : null;

        JobResponseBean bean = JobResponseBean.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .experience(
                        job.getMinExperience() != null && job.getMaxExperience() != null
                                ? (Objects.equals(job.getMinExperience(), job.getMaxExperience())
                                ? job.getMinExperience() + " years"
                                : job.getMinExperience() + "-" + job.getMaxExperience() + " years")
                                : null
                )
                .location(job.getLocation())
                .companyName(job.getCompanyName())
                .jobType(job.getJobType())
                .minSalary(job.getMinSalary())
                .maxSalary(job.getMaxSalary())
                .industry(job.getIndustry())
                .workMode(job.getWorkMode())
                .postedAt(job.getPostedAt())
                .postedBy(job.getPostedBy() != null ? job.getPostedBy().getName() : null)
                .requiredSkills(skills)
                .build();

        return EntityModel.of(bean,
                linkTo(methodOn(jobController.class).getAllJobs(null, null)).withRel("all-jobs"),
                linkTo(methodOn(jobController.class).updateJob(job.getId(), null, null)).withRel("update"),
                linkTo(methodOn(jobController.class).deleteJob(job.getId(), null)).withRel("delete"),
                linkTo(methodOn(jobController.class).partiallyUpdateJob(job.getId(), null, null)).withRel("partial-update"),
                linkTo(methodOn(JobApplicationController.class)
                        .apply(null, null, "Bearer dummy-token"))
                        .withRel("apply")
        );
    }
}
