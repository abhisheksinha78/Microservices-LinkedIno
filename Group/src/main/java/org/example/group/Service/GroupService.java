package org.example.group.Service;



import org.example.share_persistence.Entity.User;
import org.example.share_persistence.RequestBean.GroupRequestBean;
import org.example.share_persistence.ResponseBean.GroupResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;
import java.util.UUID;

public interface GroupService {
    GroupResponseBean createGroup(GroupRequestBean requestBean);
    GroupResponseBean updateGroup(UUID id, GroupRequestBean requestBean);
    Map<String,Object> deleteGroup(UUID id);
    GroupResponseBean getGroupById(UUID id);
    Page<GroupResponseBean> getAllGroups(Pageable pageable);
    Page<GroupResponseBean> searchGroupsByName(String name, Pageable pageable);
    Page<User> getAllMembersInGroup(UUID groupId, Pageable pageable);

    GroupResponseBean addUserToGroup(UUID groupId, UUID userId);

    GroupResponseBean patchGroup(UUID id, Map<String, Object> updates);

//    List<User> getAllMembersInGroup(UUID groupId);
//
//    List<User> getAllGroupsForUser(UUID userId);
}
