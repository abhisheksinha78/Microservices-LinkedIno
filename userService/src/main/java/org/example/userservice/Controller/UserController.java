
package org.example.userservice.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.share_persistence.Enum.Degree;
import org.example.share_persistence.RequestBean.UserRequestBean;
import org.example.share_persistence.ResponseBean.UserResponseBean;
import org.example.userservice.Service.UserService;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService  userService;

    @PostMapping("/save")
    public Map<String, Object> createUser(@Valid @RequestBody UserRequestBean requestDTO) {
        return userService.createUser(requestDTO);
    }

    @PostMapping("/save/bulk")
    public Map<String, Object> createUsers( @Valid @RequestBody List<UserRequestBean> users) {
        return userService.createUsers(users);
    }

    @GetMapping("/id")
    public EntityModel<UserResponseBean> getUser(@RequestHeader("Authorization") String token) {
        return userService.getUserById(token);
    }

//    @GetMapping
//    public PagedModel<EntityModel<UserResponseBean>> getAllUsers(
//            Pageable pageable,
//            PagedResourcesAssembler<UserResponseBean> assembler) {
//
//        Page<UserResponseBean> users = userService.getAllUsers(pageable);
//        return assembler.toModel(users);
//    }

    @GetMapping("/filter")
    public PageImpl<EntityModel<UserResponseBean>> filterUsers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String profileHeadline,
            @RequestParam(required = false) String postKeyword,
            @RequestParam(required = false) List<Degree> degree,
            @RequestParam(required = false) List<String> skillNames,
            @RequestParam(required = false) List<String> groupNames,
            @RequestParam(required = false) String experienceTitle,
            @RequestParam(required = false) String experienceCompany,
            @RequestParam(required = false) String experienceYears,
            Pageable pageable,
            @RequestHeader("Authorization") String token) {

        return userService.filterUsers(
                name, location, profileHeadline, postKeyword, degree,
                skillNames, groupNames, experienceTitle, experienceCompany, experienceYears,
                pageable, token
        );
    }



    @PutMapping("/me")
    public Map<String,Object> updateOwnProfile(
            @RequestBody UserRequestBean requestDTO,
            @RequestParam UUID userId) {
        return userService.updateOwnProfile(requestDTO, userId);
    }


    @PatchMapping("/{userId}")
    public Map<String,Object> partialUpdateUser(
            @PathVariable("userId") UUID userId,
            @RequestBody Map<String, Object> updates) {
        return userService.partialUpdateUser(userId, updates);
    }

    @DeleteMapping("/{userId}")
    public Map<String,Object> deleteUser(@PathVariable("userId") UUID userId) {
        return userService.deleteUser(userId);
    }

        @DeleteMapping("/all")
        public Map<String,Object> deleteUserall () {
            return userService.deleteUserall();
        }
    }



