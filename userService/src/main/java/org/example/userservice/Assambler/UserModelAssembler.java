
package org.example.userservice.Assambler;



import lombok.RequiredArgsConstructor;
import org.example.share_persistence.ResponseBean.UserResponseBean;
import org.example.userservice.Controller.UserController;
import org.springframework.hateoas.EntityModel;
import org.springframework.stereotype.Component;

import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
@RequiredArgsConstructor
public class UserModelAssembler {
    public EntityModel<UserResponseBean> toModel(UserResponseBean user, UUID loggedInUserId) {
        EntityModel<UserResponseBean> model = EntityModel.of(user);

//        // Always add self link (get user by ID)
//        model.add(linkTo(methodOn(UserController.class)
//                .getUser(String.valueOf(user.getId())))
//                .withSelfRel());


        if (user.getId().equals(loggedInUserId)) {

            model.add(linkTo(methodOn(UserController.class)
                    .partialUpdateUser(user.getId(), null))
                    .withRel("update"));

            model.add(linkTo(methodOn(UserController.class)
                    .updateOwnProfile(null, user.getId()))
                    .withRel("updateOwnProfile"));

            model.add(linkTo(methodOn(UserController.class)
                    .deleteUser(user.getId()))
                    .withRel("delete"));
        }

        return model;
    }

}

