package com.crisisgrid.responder.controller;

import com.crisisgrid.responder.dto.CreateResponderRequest;
import com.crisisgrid.responder.dto.ResponderResponse;
import com.crisisgrid.responder.dto.UpdateResponderStatusRequest;
import com.crisisgrid.responder.service.ResponderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/responders")
public class ResponderController {

    private final ResponderService responderService;

    public ResponderController(ResponderService responderService) {
        this.responderService = responderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponderResponse registerResponder(
            @Valid @RequestBody CreateResponderRequest request
    ) {
        return responderService.registerResponder(request);
    }

    @GetMapping
    public List<ResponderResponse> getAllResponders() {
        return responderService.getAllResponders();
    }

    @GetMapping("/{id}")
    public ResponderResponse getResponderById(@PathVariable UUID id) {
        return responderService.getResponderById(id);
    }

    @PatchMapping("/{id}/status")
    public ResponderResponse updateResponderStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateResponderStatusRequest request
    ) {
        return responderService.updateResponderStatus(id, request.status());
    }
}