
package org.example.userservice.Controller;


import lombok.RequiredArgsConstructor;
import org.example.share_persistence.RequestBean.SkillRequestBean;
import org.example.share_persistence.ResponseBean.SkillResponseBean;
import org.example.userservice.Service.SkillService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/users/skills")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;

    @PostMapping
    public Map<String,Object> addSkill(@RequestHeader("Authorization") String token,
                                      @RequestBody SkillRequestBean request) {
        return skillService.addSkillToUser(token, request);
    }

    @GetMapping
    public Page<SkillResponseBean> getSkills(@RequestHeader("Authorization") String token, Pageable pageable) {
        return skillService.getSkillsByUser(token, pageable);
    }

    @PostMapping("/bulk")
    public Map<String,Object> addMultipleSkills(@RequestHeader("Authorization") String token,
                                                     @RequestBody List<SkillRequestBean> requests) {
        return skillService.addMultipleSkillsToUser(token, requests);
    }

    @GetMapping("/{skillId}")
    public SkillResponseBean getSkillById(@RequestHeader("Authorization") String token,
                                          @PathVariable UUID skillId) {
        return skillService.getSkillById(token, skillId);
    }

    @PutMapping("/{skillId}")
    public SkillResponseBean updateSkill(@RequestHeader("Authorization") String token,
                                         @PathVariable UUID skillId,
                                         @RequestBody SkillRequestBean request) {
        return skillService.updateUserSkill(token, skillId, request);
    }

    @DeleteMapping("/{skillId}")
    public Map<String, Object> deleteSkill(@RequestHeader("Authorization") String token,
                                           @PathVariable UUID skillId) {
        return skillService.deleteSkillFromUser(token, skillId);
    }
}

