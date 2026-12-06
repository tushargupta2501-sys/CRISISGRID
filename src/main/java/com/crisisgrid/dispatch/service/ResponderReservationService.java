
package com.crisisgrid.dispatch.service;

import com.crisisgrid.common.exception.ResponderNotFoundException;
import com.crisisgrid.dispatch.exception.ResponderReservationException;
import com.crisisgrid.responder.domain.ResponderStatus;
import com.crisisgrid.responder.repository.ResponderRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ResponderReservationService {

    private final ResponderRepository responderRepository;

    public ResponderReservationService(
            ResponderRepository responderRepository
    ) {
        this.responderRepository = responderRepository;
    }

    public void assignResponder(UUID responderId) {

        boolean assigned = responderRepository.assignIfAvailable(responderId);

        if (assigned) {
            return;
        }

        boolean responderExists = responderRepository.findById(responderId)
                .isPresent();

        if (!responderExists) {
            throw new ResponderNotFoundException(
                    "Responder not found with ID: " + responderId
            );
        }

        throw new ResponderReservationException(
                "Responder is no longer available for assignment."
        );
    }

    public void releaseResponder(UUID responderId) {

        boolean released = responderRepository.updateStatusIfCurrent(
                responderId,
                ResponderStatus.ASSIGNED,
                ResponderStatus.AVAILABLE
        );

        if (!released) {
            throw new ResponderReservationException(
                    "Unable to release assigned responder."
            );
        }
    }
}
