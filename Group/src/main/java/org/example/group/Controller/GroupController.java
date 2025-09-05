package org.example.group.Controller;

import lombok.RequiredArgsConstructor;
import org.example.group.Service.GroupService;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.RequestBean.GroupRequestBean;
import org.example.share_persistence.ResponseBean.GroupResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;


@RestController
@RequestMapping("/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    public GroupResponseBean createGroup(@RequestBody GroupRequestBean requestBean) {
        return groupService.createGroup(requestBean);
    }

    @PutMapping("/{id}")
    public GroupResponseBean updateGroup(@PathVariable UUID id, @RequestBody GroupRequestBean requestBean) {
        return groupService.updateGroup(id, requestBean);
    }

    @DeleteMapping("/{id}")
    public Map<String,Object> deleteGroup(@PathVariable UUID id) {
        return groupService.deleteGroup(id);

    }

    @GetMapping("/{id}")
    public GroupResponseBean getGroupById(@PathVariable UUID id) {
        return groupService.getGroupById(id);
    }

    @GetMapping
    public Page<GroupResponseBean> getAllGroups(Pageable pageable) {
        return groupService.getAllGroups(pageable);
    }

    @GetMapping("/search")
    public Page<GroupResponseBean> searchGroupsByName(@RequestParam String name,Pageable pageable) {
        return groupService.searchGroupsByName(name,pageable);
    }

    @GetMapping("/{groupId}/members")
    public Page<User> getAllMembersInGroup(
            @PathVariable UUID groupId,
            Pageable pageable) {
        return groupService.getAllMembersInGroup(groupId, pageable);
    }


    @PatchMapping("/{id}")
    public GroupResponseBean patchGroup(@PathVariable UUID id, @RequestBody Map<String, Object> updates) {
        return groupService.patchGroup(id, updates);
    }


    @PostMapping("/{groupId}/members/{userId}")
    public GroupResponseBean addUserToGroup(@PathVariable UUID groupId, @PathVariable UUID userId) {
        return groupService.addUserToGroup(groupId, userId);
    }

}
