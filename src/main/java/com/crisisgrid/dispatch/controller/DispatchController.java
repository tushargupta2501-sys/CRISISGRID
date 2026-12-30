package com.crisisgrid.dispatch.controller;

import com.crisisgrid.dispatch.domain.DispatchAssignment;
import com.crisisgrid.dispatch.dto.DispatchAssignmentResponse;
import com.crisisgrid.dispatch.service.DispatchAssignmentOwnershipService;
import com.crisisgrid.dispatch.service.DispatchAssignmentService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class DispatchController {

    private final DispatchAssignmentService dispatchAssignmentService;
    private final DispatchAssignmentOwnershipService ownershipService;

    public DispatchController(
            DispatchAssignmentService dispatchAssignmentService,
            DispatchAssignmentOwnershipService ownershipService
    ) {
        this.dispatchAssignmentService = dispatchAssignmentService;
        this.ownershipService = ownershipService;
    }

    @PostMapping("/incidents/{incidentId}/dispatch")
    @ResponseStatus(HttpStatus.CREATED)
    public DispatchAssignmentResponse createAssignment(
            @PathVariable UUID incidentId
    ) {
        DispatchAssignment assignment =
                dispatchAssignmentService.createAssignment(incidentId);

        return new DispatchAssignmentResponse(assignment);
    }

    @GetMapping("/dispatch/{assignmentId}")
    public DispatchAssignmentResponse getAssignment(
            @PathVariable UUID assignmentId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        String role = jwt.getClaimAsString("role");

        DispatchAssignment assignment;

        if ("RESPONDER".equals(role)) {
            UUID userAccountId = UUID.fromString(jwt.getSubject());

            assignment = ownershipService.getAssignmentForResponder(
                    assignmentId,
                    userAccountId
            );
        } else {
            assignment =
                    dispatchAssignmentService.getAssignment(assignmentId);
        }

        return toResponse(assignment);
    }

    @PatchMapping("/dispatch/{assignmentId}/dispatch")
    public DispatchAssignmentResponse dispatchAssignment(
            @PathVariable UUID assignmentId
    ) {
        return toResponse(
                dispatchAssignmentService.dispatchAssignment(assignmentId)
        );
    }

    @PatchMapping("/dispatch/{assignmentId}/en-route")
    public DispatchAssignmentResponse markEnRoute(
            @PathVariable UUID assignmentId
    ) {
        return toResponse(
                dispatchAssignmentService.markEnRoute(assignmentId)
        );
    }

    @PatchMapping("/dispatch/{assignmentId}/arrived")
    public DispatchAssignmentResponse markArrived(
            @PathVariable UUID assignmentId
    ) {
        return toResponse(
                dispatchAssignmentService.markArrived(assignmentId)
        );
    }

    @PatchMapping("/dispatch/{assignmentId}/complete")
    public DispatchAssignmentResponse completeAssignment(
            @PathVariable UUID assignmentId
    ) {
        return toResponse(
                dispatchAssignmentService.completeAssignment(assignmentId)
        );
    }

    @PatchMapping("/dispatch/{assignmentId}/cancel")
    public DispatchAssignmentResponse cancelAssignment(
            @PathVariable UUID assignmentId
    ) {
        return toResponse(
                dispatchAssignmentService.cancelAssignment(assignmentId)
        );
    }

    private DispatchAssignmentResponse toResponse(
            DispatchAssignment assignment
    ) {
        return new DispatchAssignmentResponse(assignment);
    }
}