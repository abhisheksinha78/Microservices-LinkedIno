package org.example.jobservice.Controller;



import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.jobservice.Assambler.JobModelAssembler;
import org.example.jobservice.Service.jobpostService;
import org.example.share_persistence.RequestBean.JobRequestBean;
import org.example.share_persistence.ResponseBean.JobResponseBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/job")
@RequiredArgsConstructor
public class jobController {

    private final jobpostService jobpostService;
    private final JobModelAssembler assembler;

    @PostMapping("/jobs")
    public Map<String, Object> postJob(@Valid @RequestBody JobRequestBean jobRequest,
                                       @RequestHeader("Authorization") String token) {
        return jobpostService.postJob(token, jobRequest);
    }

    @GetMapping
    public PageImpl<EntityModel<JobResponseBean>> getAllJobs(Pageable pageable,
                                                             @RequestHeader("Authorization") String token) {
        return jobpostService.getAllJobs(token, pageable);
    }

    @GetMapping("/filter")
    public PageImpl<EntityModel<JobResponseBean>> filterJobs(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String experience,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) Double minSalary,
            @RequestParam(required = false) Double maxSalary,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String workMode,
            @RequestParam(required = false) String postedWithin,
            Pageable pageable,
            @RequestHeader("Authorization") String token
    ) {
        return jobpostService.filterJobs(token, title, companyName, skill, experience, location,
                jobType, minSalary, maxSalary, industry, workMode, postedWithin, pageable);
    }

    @PutMapping("/{jobId}")
    public JobResponseBean updateJob(@PathVariable UUID jobId,
                                     @Valid @RequestBody JobRequestBean jobRequest,
                                     @RequestHeader("Authorization") String token) {
        return jobpostService.updateJob(token, jobId, jobRequest);
    }

    @PatchMapping("/{jobId}")
    public JobResponseBean partiallyUpdateJob(@PathVariable UUID jobId,
                                              @RequestBody JobRequestBean jobRequest,
                                              @RequestHeader("Authorization") String token) {
        return jobpostService.partiallyUpdateJob(token, jobId, jobRequest);
    }

    @DeleteMapping("/{jobId}")
    public Map<String, Object> deleteJob(@PathVariable UUID jobId,
                                         @RequestHeader("Authorization") String token) {
        return jobpostService.deleteJob(token, jobId);
    }

}
