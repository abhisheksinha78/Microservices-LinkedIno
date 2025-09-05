
package org.example.userservice.Service;


import lombok.RequiredArgsConstructor;
import org.example.share_persistence.Entity.Education;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Exception.UserNotFoundException;
import org.example.share_persistence.MapBuilder.MapBuilder;
import org.example.share_persistence.Repository.EducationRepository;

import org.example.share_persistence.Repository.UserRepository;
import org.example.share_persistence.RequestBean.EducationRequestBean;
import org.example.share_persistence.ResponseBean.EducationResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EducationServiceImpl implements EducationService {

    private final EducationRepository educationRepository;
    private final UserRepository userRepository;

    Map<String,Object> map = new HashMap<>();

    @Override
    @Transactional
    public Map<String,Object> addEducation(UUID userId, EducationRequestBean request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        Education education = Education.builder()
                .school(request.getSchool())
                .degree(request.getDegree())
                .fieldOfStudy(request.getFieldOfStudy())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .description(request.getDescription())
                .user(user)
                .build();
        educationRepository.save(education);
        map.put("message","Successfully added education in userId"+ userId);
        return MapBuilder.of(map);
    }

    @Override
    public Page<EducationResponseBean> getEducationsByUser(UUID userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        return educationRepository.findByUser(user, pageable)
                .map(this::mapToResponse); // Page.map() converts entity -> DTO
    }

    @Override
    public EducationResponseBean getEducationById(UUID userId, UUID educationId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        Education education = educationRepository.findById(educationId)
                .filter(e -> e.getUser().equals(user))
                .orElseThrow(() -> new RuntimeException("Education not found for user"));

        return mapToResponse(education);
    }

    @Override
    @Transactional
    public EducationResponseBean updateEducation(UUID userId, UUID educationId, EducationRequestBean request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        Education education = educationRepository.findById(educationId)
                .filter(e -> e.getUser().equals(user))
                .orElseThrow(() -> new RuntimeException("Education not found for user"));

        education.setSchool(request.getSchool());
        education.setDegree(request.getDegree());
        education.setFieldOfStudy(request.getFieldOfStudy());
        education.setStartDate(request.getStartDate());
        education.setEndDate(request.getEndDate());
        education.setDescription(request.getDescription());

        educationRepository.save(education);
        return mapToResponse(education);
    }

    @Override
    public Map<String,Object> deleteEducation(UUID userId, UUID educationId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        Education education = educationRepository.findById(educationId)
                .filter(e -> e.getUser().equals(user))
                .orElseThrow(() -> new RuntimeException("Education not found for user"));

        educationRepository.delete(education);

        map.put("status","success");
        map.put("message","education"+educationId+" been deleted of user" + userId);
        return MapBuilder.of(map);

    }

    private EducationResponseBean mapToResponse(Education education) {
        return EducationResponseBean.builder()
                .id(education.getId())
                .school(education.getSchool())
                .degree(education.getDegree())
                .fieldOfStudy(education.getFieldOfStudy())
                .startDate(education.getStartDate())
                .endDate(education.getEndDate())
                .description(education.getDescription())
                .build();
    }
}

