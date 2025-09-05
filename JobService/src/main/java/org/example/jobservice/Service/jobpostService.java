package org.example.jobservice.Service;


import org.example.share_persistence.RequestBean.JobRequestBean;
import org.example.share_persistence.ResponseBean.JobResponseBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;

import java.util.Map;
import java.util.UUID;

public interface jobpostService {

    Map<String,Object> postJob(String token, JobRequestBean jobRequest);

    PageImpl<EntityModel<JobResponseBean>> getAllJobs(String token, Pageable pageable);

    PageImpl<EntityModel<JobResponseBean>> filterJobs(String token, String title, String companyName, String skill,
                                                      String experience, String location, String jobType, Double minSalary,
                                                      Double maxSalary, String industry, String workMode,
                                                      String postedWithin, Pageable pageable);

    JobResponseBean updateJob(String token, UUID jobId, JobRequestBean jobRequest);

    JobResponseBean partiallyUpdateJob(String token, UUID jobId, JobRequestBean jobRequest);

    Map<String,Object> deleteJob(String token, UUID jobId);
}
