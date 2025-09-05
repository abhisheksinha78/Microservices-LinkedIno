
package org.example.userservice.Service;



import lombok.RequiredArgsConstructor;
import org.example.share_persistence.AuthDetails.JwtService;
import org.example.share_persistence.Entity.UserAuthentication;
import org.example.share_persistence.Repository.UserAuthenticationRepository;
import org.example.share_persistence.Entity.Experience;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Exception.UserNotFoundException;
import org.example.share_persistence.MapBuilder.MapBuilder;
import org.example.share_persistence.Repository.ExperienceRepository;
import org.example.share_persistence.Repository.UserRepository;
import org.example.share_persistence.RequestBean.ExperienceRequestBean;
import org.example.share_persistence.ResponseBean.ExperienceResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExperienceServiceImpl implements ExperienceService {

    private final ExperienceRepository experienceRepository;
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

    private ExperienceResponseBean mapToResponse(Experience exp) {
        return ExperienceResponseBean.builder()
                .id(exp.getId())
                .title(exp.getTitle())
                .companyName(exp.getCompanyName())
                .years(exp.getYears())
                .location(exp.getLocation())
                .startDate(exp.getStartDate())
                .endDate(exp.getEndDate())
                .currentlyWorking(exp.isCurrentlyWorking())
                .description(exp.getDescription())
//                .userId(exp.getUser().getId())
                .build();
    }

    @Override
    public ExperienceResponseBean addExperience(String token , ExperienceRequestBean requestBean) {
        User user1 = getLoggedInUser(token);
//        User user = userRepository.findById(user1.getId())
//                .orElseThrow(() -> new RuntimeException("User not found"));

        Experience experience = Experience.builder()
                .title(requestBean.getTitle())
                .companyName(requestBean.getCompanyName())
                .location(requestBean.getLocation())
                .years(requestBean.getYears())
                .startDate(requestBean.getStartDate())
                .endDate(requestBean.getEndDate())
                .currentlyWorking(requestBean.isCurrentlyWorking())
                .description(requestBean.getDescription())
                .user(user1)
                .build();

        return mapToResponse(experienceRepository.save(experience));
    }

    @Override
    public ExperienceResponseBean updateExperience(String token,UUID expId, ExperienceRequestBean requestBean) {
        User user1 = getLoggedInUser(token);
        Experience experience = experienceRepository.findById(expId)
                .orElseThrow(() -> new RuntimeException("Experience not found"));

        experience.setTitle(requestBean.getTitle());
        experience.setCompanyName(requestBean.getCompanyName());
        experience.setLocation(requestBean.getLocation());
        experience.setYears(requestBean.getYears());
        experience.setStartDate(requestBean.getStartDate());
        experience.setEndDate(requestBean.getEndDate());
        experience.setCurrentlyWorking(requestBean.isCurrentlyWorking());
        experience.setDescription(requestBean.getDescription());

        return mapToResponse(experienceRepository.save(experience));
    }

    @Override
    public Map<String,Object> deleteExperience(String token) {
//        if (!experienceRepository.existsById(id)) {
//            throw new RuntimeException("Experience not found");
        User user1 = getLoggedInUser(token);
            if (!experienceRepository.existsById(user1.getId())) {
                throw new RuntimeException("Experience not found");
            }


        experienceRepository.deleteById(user1.getId());
        Map<String,Object> map = new HashMap<>();
        map.put("message",user1.getId()+"deleted successfully");
        return MapBuilder.of(map);
    }

    @Override
    public ExperienceResponseBean getExperienceById(UUID id) {
        return experienceRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Experience not found"));
    }

    @Override
    public Page<ExperienceResponseBean> getExperiencesByUserId(UUID userId, Pageable pageable) {
        return experienceRepository.findByUserId(userId, pageable)
                .map(this::mapToResponse); // Page.map() converts entity -> DTO
    }
}

