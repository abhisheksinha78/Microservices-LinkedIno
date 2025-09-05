package org.example.messageservice.Assambler;



import org.example.messageservice.Controller.MessageController;
import org.example.share_persistence.Entity.Message;
import org.example.share_persistence.ResponseBean.MessageResponseBean;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class MessageModelAssembler implements RepresentationModelAssembler<Message, EntityModel<MessageResponseBean>> {

    @Override
    public EntityModel<MessageResponseBean> toModel(Message message) {
        MessageResponseBean response = MessageResponseBean.builder()
                .id(message.getId())
                .content(message.getContent())
                .sentAt(message.getSentAt())
                .senderId(message.getSender().getId())
                .receiverId(message.getReceiver().getId())
                .build();

        return EntityModel.of(response,
//                linkTo(methodOn(MessageController.class).getMessageById(message.getId())).withSelfRel(),
                linkTo(methodOn(MessageController.class).updateMessage(message.getId(), null, null)).withRel("update"),
                linkTo(methodOn(MessageController.class).deleteMessage(message.getId(), null)).withRel("delete")
        );
    }
}
