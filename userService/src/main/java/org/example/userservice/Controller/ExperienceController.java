
package org.example.userservice.Controller;


import lombok.RequiredArgsConstructor;
import org.example.share_persistence.RequestBean.ExperienceRequestBean;
import org.example.share_persistence.ResponseBean.ExperienceResponseBean;
import org.example.userservice.Service.ExperienceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/experience")
@RequiredArgsConstructor
public class ExperienceController {

    private final ExperienceService experienceService;

    @PostMapping
    public ExperienceResponseBean addExperience(@RequestHeader("Authorization") String token, @RequestBody ExperienceRequestBean requestBean) {
        return experienceService.addExperience(token,requestBean);
    }

    @PutMapping("/{id}")
    public ExperienceResponseBean updateExperience(@RequestHeader("Authorization") String token,@PathVariable UUID expId ,@RequestBody ExperienceRequestBean requestBean) {
        return experienceService.updateExperience(token,expId, requestBean);
    }

    @DeleteMapping("/{id}")
    public Map<String,Object> deleteExperience(@RequestHeader("Authorization") String token) {
        return experienceService.deleteExperience(token);
    }

    @GetMapping("/{id}")
    public ExperienceResponseBean getExperienceById(@PathVariable UUID id) {
        return experienceService.getExperienceById(id);
    }

    @GetMapping("/user/{userId}")
    public Page<ExperienceResponseBean> getExperiencesByUserId(
            UUID userId,
            Pageable pageable) {
        return experienceService.getExperiencesByUserId(userId, pageable);
    }
}
