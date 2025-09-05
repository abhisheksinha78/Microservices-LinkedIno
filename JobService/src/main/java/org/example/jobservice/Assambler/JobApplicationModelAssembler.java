package org.example.jobservice.Assambler;

import org.example.jobservice.Controller.JobApplicationController;
import org.example.share_persistence.Entity.JobApplication;
import org.example.share_persistence.ResponseBean.JobApplicationResponseBean;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class JobApplicationModelAssembler implements RepresentationModelAssembler<JobApplication, EntityModel<JobApplicationResponseBean>> {

    @Override
    public EntityModel<JobApplicationResponseBean> toModel(JobApplication app) {
        JobApplicationResponseBean bean = JobApplicationResponseBean.builder()
                .id(app.getId())
                .appliedAt(app.getAppliedAt())
                .status(app.getStatus())
                .userName(app.getUser() != null ? app.getUser().getName() : null)
                .jobId(app.getJob() != null ? app.getJob().getId() : null)
                .resumeFileName(app.getResumeFileName())
                .build();

        EntityModel<JobApplicationResponseBean> model = EntityModel.of(bean,
                linkTo(methodOn(JobApplicationController.class).getJobApplicationById(app.getId(), null)).withSelfRel(),
                linkTo(methodOn(JobApplicationController.class).downloadResume(app.getId(), null)).withRel("download-resume")
        );

        // Applicant actions (delete/update self)
        model.add(linkTo(methodOn(JobApplicationController.class).deleteJobApplication(app.getId(), null)).withRel("delete"));
        model.add(linkTo(methodOn(JobApplicationController.class).updateOwnApplication(app.getId(), null, null)).withRel("update"));

        // Poster actions (view all, update status)
        if (app.getJob() != null && app.getJob().getId() != null) {
            model.add(linkTo(methodOn(JobApplicationController.class).getApplicationsByJobId(app.getJob().getId(), null, null)).withRel("job-applications"));
            model.add(linkTo(methodOn(JobApplicationController.class).updateStatus(app.getId(), null, null)).withRel("update-status"));
        }

        // Convenience: my applications + apply
        model.add(linkTo(methodOn(JobApplicationController.class).getMyApplications(null, null)).withRel("my-applications"));

        return model;
    }
}
