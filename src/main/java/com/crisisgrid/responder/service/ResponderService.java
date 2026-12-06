
package com.crisisgrid.responder.service;

import com.crisisgrid.common.exception.InvalidResponderStatusTransitionException;
import com.crisisgrid.common.exception.ResponderNotFoundException;
import com.crisisgrid.responder.domain.Responder;
import com.crisisgrid.responder.domain.ResponderStatus;
import com.crisisgrid.responder.dto.CreateResponderRequest;
import com.crisisgrid.responder.dto.ResponderResponse;
import com.crisisgrid.responder.repository.ResponderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ResponderService {

    private final ResponderRepository responderRepository;

    public ResponderService(ResponderRepository responderRepository) {
        this.responderRepository = responderRepository;
    }

    public ResponderResponse registerResponder(CreateResponderRequest request) {

        Responder responder = Responder.register(
                request.name(),
                request.type(),
                request.contactNumber()
        );

        Responder savedResponder = responderRepository.save(responder);

        return new ResponderResponse(savedResponder);
    }

    public List<ResponderResponse> getAllResponders() {

        return responderRepository.findAll()
                .stream()
                .map(ResponderResponse::new)
                .toList();
    }

    public ResponderResponse getResponderById(UUID id) {

        Responder responder = responderRepository.findById(id)
                .orElseThrow(() -> new ResponderNotFoundException(
                        "Responder not found with ID: " + id
                ));

        return new ResponderResponse(responder);
    }


    public ResponderResponse updateResponderStatus(
            UUID id,
            ResponderStatus requestedStatus
    ) {
        Responder responder = responderRepository.findById(id)
                .orElseThrow(() -> new ResponderNotFoundException(
                        "Responder not found with ID: " + id
                ));

        ResponderStatus currentStatus = responder.getStatus();

        boolean validTransition = switch (currentStatus) {
            case AVAILABLE -> requestedStatus == ResponderStatus.ASSIGNED
                    || requestedStatus == ResponderStatus.OFF_DUTY
                    || requestedStatus == ResponderStatus.ON_LEAVE
                    || requestedStatus == ResponderStatus.UNAVAILABLE;

            case ASSIGNED -> requestedStatus == ResponderStatus.ON_DUTY
                    || requestedStatus == ResponderStatus.AVAILABLE;

            case ON_DUTY -> requestedStatus == ResponderStatus.BUSY
                    || requestedStatus == ResponderStatus.OFF_DUTY
                    || requestedStatus == ResponderStatus.UNAVAILABLE;

            case BUSY -> requestedStatus == ResponderStatus.AVAILABLE
                    || requestedStatus == ResponderStatus.ON_DUTY;

            case OFF_DUTY, ON_LEAVE, UNAVAILABLE ->
                    requestedStatus == ResponderStatus.AVAILABLE;
        };

        if (!validTransition) {
            throw new InvalidResponderStatusTransitionException(
                    "Invalid responder status transition: "
                            + currentStatus + " -> " + requestedStatus
            );
        }

        boolean updated = responderRepository.updateStatusIfCurrent(
                id,
                currentStatus,
                requestedStatus
        );

        if (!updated) {
            throw new InvalidResponderStatusTransitionException(
                    "Responder status changed before the update could be completed. "
                            + "Please retrieve the latest responder status and retry."
            );
        }

        Responder updatedResponder = responderRepository.findById(id)
                .orElseThrow(() -> new ResponderNotFoundException(
                        "Responder not found with ID: " + id
                ));

        return new ResponderResponse(updatedResponder);
    }

}
