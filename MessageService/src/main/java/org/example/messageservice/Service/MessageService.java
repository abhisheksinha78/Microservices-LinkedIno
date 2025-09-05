package org.example.messageservice.Service;



import org.example.share_persistence.RequestBean.MessageRequestBean;
import org.example.share_persistence.ResponseBean.MessageResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface MessageService {

    @Transactional
    EntityModel<MessageResponseBean> sendMessage(MessageRequestBean request, String token);

    Page<EntityModel<MessageResponseBean>> getConversation(UUID otherUserId, String token, Pageable pageable);

    @Transactional
    EntityModel<MessageResponseBean> updateMessage(UUID messageId, String newContent, String token);

    @Transactional
    void deleteMessage(UUID messageId, String token);

    List<EntityModel<MessageResponseBean>> getAllMessagesSentByUser(String token);

    List<EntityModel<MessageResponseBean>> getAllMessagesReceived(String token);

//    List<EntityModel<UserResponseBean>> getAllReceiversByUser(String token);
}
