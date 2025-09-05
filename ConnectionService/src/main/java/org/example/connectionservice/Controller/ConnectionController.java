package org.example.connectionservice.Controller;


import lombok.RequiredArgsConstructor;
import org.example.connectionservice.Assambler.ConnectionModelAssembler;

import org.example.connectionservice.Service.ConnectionServiceImpl;
import org.example.share_persistence.RequestBean.ConnectionRequestBean;
import org.example.share_persistence.ResponseBean.ConnectionResponseBean;
import org.example.share_persistence.ResponseBean.UserResponseBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/connections")
@RequiredArgsConstructor
public class ConnectionController {

    private final ConnectionServiceImpl connectionService;

    //Send request
    @PostMapping("/request")
    public EntityModel<ConnectionResponseBean> sendConnectionRequest(
            @RequestBody ConnectionRequestBean request,
            @RequestHeader("Authorization") String token) {

        ConnectionResponseBean response = connectionService.sendConnectionRequest(request, token);
        UUID loggedInUserId = connectionService.getLoggedInUser(token).getId();
        return ConnectionModelAssembler.toModel(response, loggedInUserId);
    }

    // Accept request
    @PostMapping("/accept/{connectionId}")
    public EntityModel<ConnectionResponseBean> acceptConnectionRequest(
            @PathVariable UUID connectionId,
            @RequestHeader("Authorization") String token) {

        ConnectionResponseBean response = connectionService.acceptConnectionRequest(connectionId, token);
        UUID loggedInUserId = connectionService.getLoggedInUser(token).getId();
        return ConnectionModelAssembler.toModel(response, loggedInUserId);
    }

    // Get accepted connections (LinkedIn style → “My Network”)
    @GetMapping("/{userId}/connections/accepted")
    public CollectionModel<EntityModel<UserResponseBean>> getAcceptedConnections(@PathVariable UUID userId) {
        List<UserResponseBean> connections = connectionService.getAcceptedConnections(userId);

        List<EntityModel<UserResponseBean>> models = connections.stream()
                .map(user -> EntityModel.of(user,
                        linkTo(methodOn(ConnectionController.class).getAcceptedConnections(userId)).withSelfRel()
                ))
                .collect(Collectors.toList());

        return CollectionModel.of(models,
                linkTo(methodOn(ConnectionController.class).getAcceptedConnections(userId)).withSelfRel());
    }

    // Reject request
    @PostMapping("/reject/{connectionId}")
    public EntityModel<ConnectionResponseBean> rejectRequest(
            @PathVariable UUID connectionId,
            @RequestHeader("Authorization") String token) {

        ConnectionResponseBean response = connectionService.rejectConnectionRequest(connectionId, token);
        UUID loggedInUserId = connectionService.getLoggedInUser(token).getId();
        return ConnectionModelAssembler.toModel(response, loggedInUserId);
    }

    // Get connections by status
    @GetMapping
    public CollectionModel<EntityModel<ConnectionResponseBean>> getConnectionsByStatus(
            @RequestParam(required = false) String status,
            @RequestHeader("Authorization") String token,
            Pageable pageable) {

        Page<ConnectionResponseBean> connections = connectionService.getConnectionsByStatus(status, token, pageable);
        UUID loggedInUserId = connectionService.getLoggedInUser(token).getId();

        List<EntityModel<ConnectionResponseBean>> models = connections.getContent().stream()
                .map(conn -> ConnectionModelAssembler.toModel(conn, loggedInUserId))
                .collect(Collectors.toList());

        return CollectionModel.of(models,
                linkTo(methodOn(ConnectionController.class).getConnectionsByStatus(status, token, pageable)).withSelfRel());
    }

    // Delete connection
    @DeleteMapping("/{connectionId}")
    public Map<String, Object> deleteConnection(
            @PathVariable UUID connectionId,
            @RequestHeader("Authorization") String token) {
        return connectionService.deleteConnection(connectionId, token);
    }
}