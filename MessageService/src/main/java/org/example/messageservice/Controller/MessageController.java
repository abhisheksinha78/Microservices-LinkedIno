package org.example.messageservice.Controller;


import lombok.RequiredArgsConstructor;

import org.example.messageservice.Service.MessageService;
import org.example.share_persistence.RequestBean.MessageRequestBean;
import org.example.share_persistence.ResponseBean.MessageResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    public EntityModel<MessageResponseBean> sendMessage(
            @RequestBody MessageRequestBean request,
            @RequestHeader("Authorization") String token) {
        return messageService.sendMessage(request, token);
    }

    @GetMapping("/conversation/{otherUserId}")
    public Page<EntityModel<MessageResponseBean>> getConversation(
            @PathVariable UUID otherUserId,
            @RequestHeader("Authorization") String token,
            Pageable pageable) {
        return messageService.getConversation(otherUserId, token, pageable);
    }

    @PatchMapping("/{id}")
    public EntityModel<MessageResponseBean> updateMessage(
            @PathVariable UUID id,
            @RequestBody Map<String, String> body,
            @RequestHeader("Authorization") String token) {
        return messageService.updateMessage(id, body.get("content"), token);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteMessage(
            @PathVariable UUID id,
            @RequestHeader("Authorization") String token) {
        messageService.deleteMessage(id, token);
        return Map.of("message", "Message deleted successfully");
    }

    @GetMapping("/sent")
    public List<EntityModel<MessageResponseBean>> getAllMessagesSentByUser(
            @RequestHeader("Authorization") String token) {
        return messageService.getAllMessagesSentByUser(token);
    }

    @GetMapping("/received")
    public List<EntityModel<MessageResponseBean>> getAllMessagesReceived(
            @RequestHeader("Authorization") String token) {
        return messageService.getAllMessagesReceived(token);
    }


}