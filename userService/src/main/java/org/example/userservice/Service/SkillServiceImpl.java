
package org.example.userservice.Service;

import lombok.RequiredArgsConstructor;
import org.example.share_persistence.AuthDetails.JwtService;
import org.example.share_persistence.Entity.UserAuthentication;
import org.example.share_persistence.Repository.UserAuthenticationRepository;
import org.example.share_persistence.Entity.Skill;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Exception.UserNotFoundException;
import org.example.share_persistence.Repository.SkillRepository;
import org.example.share_persistence.Repository.UserRepository;
import org.example.share_persistence.RequestBean.SkillRequestBean;
import org.example.share_persistence.ResponseBean.SkillResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final UserAuthenticationRepository userAuthenticationRepository;

    // get logged-in user from JWT
    @Override
    public User getLoggedInUser(String token) {
        String jwt = token.replace("Bearer ", "");
        String username = jwtService.extractUsername(jwt);

        UserAuthentication auth = userAuthenticationRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Logged-in user not found"));

        return auth.getUser();
    }

    @Override
    @Transactional
    public Map<String,Object> addSkillToUser(String token, SkillRequestBean request) {
        User user = getLoggedInUser(token);
//        return addMultipleSkillsToUser(user.getId(), List.of(request)).get(0);
        Skill skill = skillRepository.findFirstByNameIgnoreCase(request.getName())
                .orElseGet(() -> {

                    Skill newSkill = Skill.builder()
                            .name(request.getName())
                            .build();
                    return skillRepository.save(newSkill);
                });


        if (!user.getSkills().contains(skill)) {
            user.getSkills().add(skill);
            skill.getUsers().add(user);
        }
        userRepository.save(user);
        return Map.of("message","skills added successfully");
    }

    @Transactional
    public Map<String,Object> addMultipleSkillsToUser(String token, List<SkillRequestBean> requests) {
        User user1 = getLoggedInUser(token);
        User user = userRepository.findById(user1.getId())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + user1.getId()));

        List<Skill> processedSkills = new ArrayList<>();

        for (SkillRequestBean request : requests) {
            String skillName = request.getName().trim();


            Skill skill = skillRepository.findFirstByNameIgnoreCase(skillName)
                    .orElseGet(() -> {

                        Skill newSkill = Skill.builder()
                                .name(skillName)
                                .build();
                        return skillRepository.save(newSkill);
                    });


            if (!user.getSkills().contains(skill)) {
                user.getSkills().add(skill);
//                skill.getUsers().add(user);
            }

            processedSkills.add(skill);
        }


        userRepository.save(user);

        return Map.of("message","skills added successfully");
    }


    @Override
    public Page<SkillResponseBean> getSkillsByUser(String token, Pageable pageable) {
        User user1 = getLoggedInUser(token);
        User user = userRepository.findById(user1.getId())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + user1.getId()));

        List<SkillResponseBean> skills = user.getSkills()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), skills.size());

        List<SkillResponseBean> paginatedSkills = skills.subList(start, end);

        return new PageImpl<>(paginatedSkills, pageable, skills.size());
    }

    @Override
    public SkillResponseBean getSkillById(String token, UUID skillId) {
        User  user1 = getLoggedInUser(token);
        User user = userRepository.findById(user1.getId())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + user1.getId()));

        return user.getSkills()
                .stream()
                .filter(skill -> skill.getId().equals(skillId))
                .findFirst()
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Skill not found for this user"));
    }

    @Override
    @Transactional
    public SkillResponseBean updateUserSkill(String token, UUID skillId, SkillRequestBean request) {
        User user1 = getLoggedInUser(token);
        User user = userRepository.findById(user1.getId())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + user1.getId()));

        Skill skill = user.getSkills()
                .stream()
                .filter(s -> s.getId().equals(skillId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Skill not found for this user"));

        skill.setName(request.getName());
        skillRepository.save(skill);

        return mapToResponse(skill);
    }

    @Override
    @Transactional
    public Map<String, Object> deleteSkillFromUser(String token, UUID skillId) {
        User user1 = getLoggedInUser(token);
        User user = userRepository.findById(user1.getId())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + user1.getId()));

        Skill skill = user.getSkills()
                .stream()
                .filter(s -> s.getId().equals(skillId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Skill not found for this user"));

        user.getSkills().remove(skill);
        skill.getUsers().remove(user);

        userRepository.save(user);
        skillRepository.save(skill);
        Map<String, Object> response = new HashMap<>();
        response.put("success", "true");
        response.put("message", "Skill deleted successfully");
        return response;
    }

    private SkillResponseBean mapToResponse(Skill skill) {
        return SkillResponseBean.builder()
                .id(skill.getId())
                .name(skill.getName())
                .build();
    }
}
