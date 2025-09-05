package org.example.group.Service;


import lombok.RequiredArgsConstructor;

import org.example.share_persistence.Entity.Group;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.MapBuilder.MapBuilder;
import org.example.share_persistence.Repository.GroupRepository;
import org.example.share_persistence.Repository.UserRepository;
import org.example.share_persistence.RequestBean.GroupRequestBean;
import org.example.share_persistence.ResponseBean.GroupResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;


    @Override
    public GroupResponseBean createGroup(GroupRequestBean requestBean) {

        Group group = Group.builder()
                .name(requestBean.getName())
                .description(requestBean.getDescription())
                .build();
        Group savedGroup = groupRepository.save(group);
        return mapToResponseBean(savedGroup);
    }

    @Override
    public GroupResponseBean updateGroup(UUID id, GroupRequestBean requestBean) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Group not found with ID: " + id));

        group.setName(requestBean.getName());
        group.setDescription(requestBean.getDescription());

        Group updatedGroup = groupRepository.save(group);
        return mapToResponseBean(updatedGroup);
    }


    @Override
    public GroupResponseBean patchGroup(UUID id, Map<String, Object> updates) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Group not found with ID: " + id));

        if (updates.containsKey("name")) {
            group.setName(updates.get("name").toString());
        }
        if (updates.containsKey("description")) {
            group.setDescription(updates.get("description").toString());
        }

        Group updatedGroup = groupRepository.save(group);
        return mapToResponseBean(updatedGroup);
    }


    @Override
    public Map<String,Object> deleteGroup(UUID id) {
        if (!groupRepository.existsById(id)) {
            throw new RuntimeException("Group not found with ID: " + id);
        }
        groupRepository.deleteById(id);
        return MapBuilder.of("message", "Group with ID " + id + " deleted successfully");
    }


    @Override
    public GroupResponseBean getGroupById(UUID id) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Group not found with ID: " + id));
        return mapToResponseBean(group);
    }


    @Override
    public Page<GroupResponseBean> getAllGroups(Pageable pageable) {
        return groupRepository.findAll(pageable)
                .map(this::mapToResponseBean);
    }


    @Override
    public GroupResponseBean addUserToGroup(UUID groupId, UUID userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found with ID: " + groupId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        group.getMembers().add(user);
        Group updatedGroup = groupRepository.save(group);

        return mapToResponseBean(updatedGroup);
    }


    @Override
    public Page<User> getAllMembersInGroup(UUID groupId, Pageable pageable) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found with ID: " + groupId));

        List<User> members = group.getMembers();

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), members.size());
        List<User> subList = members.subList(start, end);

        return new PageImpl<>(subList, pageable, members.size());
    }


    @Override
    public Page<GroupResponseBean> searchGroupsByName(String name, Pageable pageable) {
        return groupRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(this::mapToResponseBean);
    }


    private GroupResponseBean mapToResponseBean(Group group) {
        return GroupResponseBean.builder()
                .id(group.getId())
                .name(group.getName())
                .description(group.getDescription())
                .build();
    }
}
