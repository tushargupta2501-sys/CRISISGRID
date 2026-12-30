
package com.crisisgrid.dispatch.service;

import com.crisisgrid.dispatch.domain.DispatchAssignment;
import com.crisisgrid.dispatch.repository.DispatchAssignmentRepository;
import com.crisisgrid.responder.persistence.ResponderJpaEntity;
import com.crisisgrid.responder.persistence.SpringDataResponderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class DispatchAssignmentOwnershipService {

    private final DispatchAssignmentRepository assignmentRepository;
    private final SpringDataResponderRepository responderRepository;

    public DispatchAssignmentOwnershipService(
            DispatchAssignmentRepository assignmentRepository,
            SpringDataResponderRepository responderRepository
    ) {
        this.assignmentRepository = assignmentRepository;
        this.responderRepository = responderRepository;
    }

    public DispatchAssignment getAssignmentForResponder(
            UUID assignmentId,
            UUID userAccountId
    ) {
        ResponderJpaEntity responder = responderRepository
                .findByUserAccountId(userAccountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "No responder profile is linked to this account."
                ));

        DispatchAssignment assignment = assignmentRepository
                .findById(assignmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Dispatch assignment not found."
                ));

        if (!assignment.getResponderId().equals(responder.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to access this assignment."
            );
        }

        return assignment;
    }
}
