
package org.example.userservice.Service;


import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Enum.Degree;
import org.example.share_persistence.RequestBean.UserRequestBean;
import org.example.share_persistence.ResponseBean.UserResponseBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public interface UserService {

    // get logged-in user from JWT
    User getLoggedInUser(String token);

    Map<String, Object> createUser(UserRequestBean dto);

    Map<String, Object> createUsers(List<UserRequestBean> dtos);

    EntityModel<UserResponseBean> getUserById(String token);

//    UserResponseBean updateUser(UUID userId, UserRequestBean dto);

    //    update fully

    Map<String,Object> updateOwnProfile(UserRequestBean dto, UUID userId);

    Map<String,Object> partialUpdateUser(UUID userId, Map<String, Object> updates);

    PageImpl<EntityModel<UserResponseBean>> filterUsers(
            String name,
            String location,
            String profileHeadline,
            String postKeyword,
            List<Degree> degrees,
            List<String> skillNames,
            List<String> groupNames,
            String experienceTitle,
            String experienceCompany,
            String experienceYears,
            Pageable pageable,
            String token);

    Map<String, Object> deleteUser(UUID userId);

    Map<String, Object> deleteUserall();

}

