
package com.crisisgrid.dispatch.controller;

import com.crisisgrid.dispatch.domain.DispatchAssignment;
import com.crisisgrid.dispatch.dto.DispatchAssignmentResponse;
import com.crisisgrid.dispatch.service.DispatchAssignmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class DispatchController {

    private final DispatchAssignmentService dispatchAssignmentService;

    public DispatchController(
            DispatchAssignmentService dispatchAssignmentService
    ) {
        this.dispatchAssignmentService = dispatchAssignmentService;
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
            @PathVariable UUID assignmentId
    ) {
        return toResponse(
                dispatchAssignmentService.getAssignment(assignmentId)
        );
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
