package org.example.connectionservice.Assambler;


import org.example.connectionservice.Controller.ConnectionController;
import org.example.share_persistence.Enum.ConnectionStatus;
import org.example.share_persistence.ResponseBean.ConnectionResponseBean;
import org.springframework.hateoas.EntityModel;

import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

public class ConnectionModelAssembler {

    public static EntityModel<ConnectionResponseBean> toModel(ConnectionResponseBean connection, UUID loggedInUserId) {
        EntityModel<ConnectionResponseBean> model = EntityModel.of(connection);

        UUID connectionId = connection.getId();

        // 🔹 If connection is PENDING
        if (connection.getConnectionType() == ConnectionStatus.PENDING) {
            if (connection.getConnectedUserId().equals(loggedInUserId)) {
                // Receiver can Accept or Reject
                model.add(linkTo(methodOn(ConnectionController.class)
                        .acceptConnectionRequest(connectionId, null)).withRel("accept"));
                model.add(linkTo(methodOn(ConnectionController.class)
                        .rejectRequest(connectionId, null)).withRel("reject"));
            }
            if (connection.getUserId().equals(loggedInUserId)) {
                // Sender can Cancel/Delete
                model.add(linkTo(methodOn(ConnectionController.class)
                        .deleteConnection(connectionId, null)).withRel("cancel"));
            }
        }

        // 🔹 If ACCEPTED → both can delete
        if (connection.getConnectionType() == ConnectionStatus.ACCEPTED) {
            model.add(linkTo(methodOn(ConnectionController.class)
                    .deleteConnection(connectionId, null)).withRel("remove"));
        }

        // 🔹 Always include self link
        model.add(linkTo(methodOn(ConnectionController.class)
                .getConnectionsByStatus(null, null, null)).withRel("all-connections"));

        return model;
    }
}
