
package org.example.userservice.Controller;



import lombok.RequiredArgsConstructor;
import org.example.share_persistence.RequestBean.EducationRequestBean;
import org.example.share_persistence.ResponseBean.EducationResponseBean;
import org.example.userservice.Service.EducationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/users/{userId}/educations")
@RequiredArgsConstructor
public class EducationController {

    private final EducationService educationService;

    @PostMapping
    public Map<String,Object> addEducation(@PathVariable UUID userId,
                                              @RequestBody EducationRequestBean request) {
        return educationService.addEducation(userId, request);
    }

    @GetMapping("/user")
    public Page<EducationResponseBean> getEducationsByUser(
            @PathVariable UUID userId,
            Pageable pageable) {
        return educationService.getEducationsByUser(userId, pageable);
    }

    @GetMapping("/{educationId}")
    public EducationResponseBean getEducationById(@PathVariable UUID userId,
                                                  @PathVariable UUID educationId) {
        return educationService.getEducationById(userId, educationId);
    }

    @PutMapping("/{educationId}")
    public EducationResponseBean updateEducation(@PathVariable UUID userId,
                                                 @PathVariable UUID educationId,
                                                 @RequestBody EducationRequestBean request) {
        return educationService.updateEducation(userId, educationId, request);
    }

    @DeleteMapping("/{educationId}")
    public Map<String,Object> deleteEducation(@PathVariable UUID userId,
                               @PathVariable UUID educationId) {
        return  educationService.deleteEducation(userId, educationId);
    }
}

