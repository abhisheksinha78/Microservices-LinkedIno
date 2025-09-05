package org.example.messageservice.Service;


import lombok.RequiredArgsConstructor;

import org.example.messageservice.Assambler.MessageModelAssembler;
import org.example.share_persistence.AuthDetails.JwtService;
import org.example.share_persistence.Entity.Message;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Entity.UserAuthentication;
import org.example.share_persistence.Exception.UserNotFoundException;
import org.example.share_persistence.Repository.MessageRepository;
import org.example.share_persistence.Repository.UserAuthenticationRepository;
import org.example.share_persistence.Repository.UserRepository;
import org.example.share_persistence.RequestBean.MessageRequestBean;
import org.example.share_persistence.ResponseBean.MessageResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final UserAuthenticationRepository userAuthenticationRepository;
    private final MessageModelAssembler messageModelAssembler;

    private User getLoggedInUser(String token) {
        String jwt = token.replace("Bearer ", "");
        String username = jwtService.extractUsername(jwt);

        UserAuthentication auth = userAuthenticationRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Logged-in user not found"));

        return auth.getUser();
    }

    @Transactional
    @Override
    public EntityModel<MessageResponseBean> sendMessage(MessageRequestBean request, String token) {
        User sender = getLoggedInUser(token);

        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new UserNotFoundException("Receiver not found: " + request.getReceiverId()));

        Message message = Message.builder()
                .content(request.getContent())
                .sentAt(LocalDateTime.now())
                .sender(sender)
                .receiver(receiver)
                .build();

        messageRepository.save(message);

        return messageModelAssembler.toModel(message);
    }

    @Override
    public Page<EntityModel<MessageResponseBean>> getConversation(UUID otherUserId, String token, Pageable pageable) {
        User loggedInUser = getLoggedInUser(token);

        User otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + otherUserId));

        List<Message> messages = messageRepository
                .findBySenderIdAndReceiverIdOrReceiverIdAndSenderId(
                        loggedInUser.getId(), otherUser.getId(),
                        loggedInUser.getId(), otherUser.getId(),
                        pageable
                );

        return (Page<EntityModel<MessageResponseBean>>) messages.stream()
                .map(message -> messageModelAssembler.toModel(message))
                .toList();
    }


    @Transactional
    @Override
    public EntityModel<MessageResponseBean> updateMessage(UUID messageId, String newContent, String token) {
        User loggedInUser = getLoggedInUser(token);

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!message.getSender().getId().equals(loggedInUser.getId())) {
            throw new RuntimeException("You can only update your own messages");
        }

        message.setContent(newContent);
        messageRepository.save(message);

        return messageModelAssembler.toModel(message);
    }

    @Transactional
    @Override
    public void deleteMessage(UUID messageId, String token) {
        User loggedInUser = getLoggedInUser(token);

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!message.getSender().getId().equals(loggedInUser.getId())) {
            throw new RuntimeException("You can only delete your own messages");
        }

        messageRepository.delete(message);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EntityModel<MessageResponseBean>> getAllMessagesSentByUser(String token) {
        User sender = getLoggedInUser(token);
        List<Message> messages = messageRepository.findBySenderId(sender.getId());

        return messages.stream()
                .map(messageModelAssembler::toModel)
                .toList();
    }

    public List<EntityModel<MessageResponseBean>> getAllMessagesReceived(String token) {
        User loggedInUser = getLoggedInUser(token);
        List<Message> messages = messageRepository.findByReceiverOrderBySentAtDesc(loggedInUser);


        return messages.stream()
                .map(messageModelAssembler::toModel)
                .toList();
    }

}
