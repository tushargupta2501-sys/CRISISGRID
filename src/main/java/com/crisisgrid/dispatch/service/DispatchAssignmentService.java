
package com.crisisgrid.dispatch.service;

import com.crisisgrid.common.exception.IncidentNotFoundException;
import com.crisisgrid.dispatch.domain.DispatchAssignment;
import com.crisisgrid.dispatch.domain.DispatchCandidate;
import com.crisisgrid.dispatch.domain.DispatchStatus;
import com.crisisgrid.dispatch.exception.ResourceReservationException;
import com.crisisgrid.dispatch.exception.ResponderReservationException;
import com.crisisgrid.dispatch.repository.DispatchAssignmentRepository;
import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.incident.domain.IncidentStatus;
import com.crisisgrid.incident.repository.IncidentRepository;
import com.crisisgrid.resources.domain.ResourceStatus;
import com.crisisgrid.resources.repository.ResourceRepository;
import com.crisisgrid.responder.domain.ResponderStatus;
import com.crisisgrid.responder.repository.ResponderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class DispatchAssignmentService {

    private static final Logger log =
            LoggerFactory.getLogger(DispatchAssignmentService.class);

    private static final double AVERAGE_SPEED_KMH = 40.0;

    private final IncidentRepository incidentRepository;
    private final ResourceRepository resourceRepository;
    private final ResponderRepository responderRepository;
    private final DispatchCandidateSelectionService candidateSelectionService;
    private final ResourceReservationService resourceReservationService;
    private final ResponderReservationService responderReservationService;
    private final DispatchAssignmentRepository assignmentRepository;

    public DispatchAssignmentService(
            IncidentRepository incidentRepository,
            ResourceRepository resourceRepository,
            ResponderRepository responderRepository,
            DispatchCandidateSelectionService candidateSelectionService,
            ResourceReservationService resourceReservationService,
            ResponderReservationService responderReservationService,
            DispatchAssignmentRepository assignmentRepository
    ) {
        this.incidentRepository = incidentRepository;
        this.resourceRepository = resourceRepository;
        this.responderRepository = responderRepository;
        this.candidateSelectionService = candidateSelectionService;
        this.resourceReservationService = resourceReservationService;
        this.responderReservationService = responderReservationService;
        this.assignmentRepository = assignmentRepository;
    }

    // --------------------------------------------------
    // CREATE ASSIGNMENT
    // --------------------------------------------------

    public DispatchAssignment createAssignment(UUID incidentId) {

        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "Incident not found with ID: " + incidentId
                ));

        boolean claimed = incidentRepository.updateStatusIfCurrent(
                incidentId,
                IncidentStatus.TRIAGED,
                IncidentStatus.ASSIGNING
        );

        if (!claimed) {
            throw conflict(
                    "Incident must be in TRIAGED status before dispatch assignment."
            );
        }

        try {

            List<DispatchCandidate> candidates =
                    candidateSelectionService.findDispatchCandidates(
                            incident,
                            resourceRepository.findAll(),
                            AVERAGE_SPEED_KMH
                    );

            if (candidates.isEmpty()) {
                throw conflict(
                        "No suitable available resource and responder combination found."
                );
            }

            for (DispatchCandidate candidate : candidates) {

                DispatchAssignment assignment =
                        tryCandidate(incidentId, candidate);

                if (assignment != null) {
                    return assignment;
                }
            }

            throw conflict(
                    "Suitable resources or responders are no longer available."
            );

        } catch (RuntimeException exception) {

            boolean restored = incidentRepository.updateStatusIfCurrent(
                    incidentId,
                    IncidentStatus.ASSIGNING,
                    IncidentStatus.TRIAGED
            );

            if (!restored) {
                log.error(
                        "Could not restore incident {} to TRIAGED status",
                        incidentId
                );
            }

            throw exception;
        }
    }

    private DispatchAssignment tryCandidate(
            UUID incidentId,
            DispatchCandidate candidate
    ) {

        UUID resourceId =
                candidate.resourceCandidate().resource().getId();

        UUID responderId = candidate.responder().getId();

        boolean resourceReserved = false;
        boolean responderAssigned = false;
        boolean assignmentSaved = false;

        DispatchAssignment assignment = null;

        try {

            resourceReservationService.reserveResource(resourceId);
            resourceReserved = true;

            responderReservationService.assignResponder(responderId);
            responderAssigned = true;

            assignment = DispatchAssignment.assign(
                    incidentId,
                    resourceId,
                    responderId
            );

            boolean saved = assignmentRepository.saveIfNoActiveAssignment(
                    assignment
            );

            if (!saved) {
                throw conflict(
                        "An active dispatch assignment already exists for this incident."
                );
            }

            assignmentSaved = true;

            boolean incidentAssigned =
                    incidentRepository.updateStatusIfCurrent(
                            incidentId,
                            IncidentStatus.ASSIGNING,
                            IncidentStatus.ASSIGNED
                    );

            if (!incidentAssigned) {
                throw conflict(
                        "Incident status changed during dispatch assignment."
                );
            }

            return assignment;

        } catch (
                ResourceReservationException
                | ResponderReservationException exception
        ) {

            rollback(
                    resourceId,
                    responderId,
                    resourceReserved,
                    responderAssigned,
                    assignment,
                    assignmentSaved
            );

            return null;

        } catch (RuntimeException exception) {

            rollback(
                    resourceId,
                    responderId,
                    resourceReserved,
                    responderAssigned,
                    assignment,
                    assignmentSaved
            );

            throw exception;
        }
    }

    // --------------------------------------------------
    // DISPATCH ASSIGNMENT
    // --------------------------------------------------

    public DispatchAssignment dispatchAssignment(UUID assignmentId) {

        DispatchAssignment assignment = findAssignment(assignmentId);

        UUID resourceId = assignment.getResourceId();
        UUID responderId = assignment.getResponderId();
        UUID incidentId = assignment.getIncidentId();

        boolean resourceUpdated = false;
        boolean responderUpdated = false;
        boolean incidentUpdated = false;

        try {

            resourceUpdated = resourceRepository.updateStatusIfCurrent(
                    resourceId,
                    ResourceStatus.RESERVED,
                    ResourceStatus.ASSIGNED
            );

            if (!resourceUpdated) {
                throw conflict("Resource is not in RESERVED status.");
            }

            responderUpdated = responderRepository.updateStatusIfCurrent(
                    responderId,
                    ResponderStatus.ASSIGNED,
                    ResponderStatus.ON_DUTY
            );

            if (!responderUpdated) {
                throw conflict("Responder is not in ASSIGNED status.");
            }

            incidentUpdated = incidentRepository.updateStatusIfCurrent(
                    incidentId,
                    IncidentStatus.ASSIGNED,
                    IncidentStatus.DISPATCHED
            );

            if (!incidentUpdated) {
                throw conflict("Incident is not in ASSIGNED status.");
            }

            boolean assignmentUpdated = assignmentRepository.updateIfStatus(
                    assignmentId,
                    DispatchStatus.ASSIGNED,
                    DispatchAssignment::dispatch
            );

            if (!assignmentUpdated) {
                throw conflict(
                        "Assignment is no longer in ASSIGNED status."
                );
            }

            return findAssignment(assignmentId);

        } catch (RuntimeException exception) {

            if (incidentUpdated) {
                restoreIncident(
                        incidentId,
                        IncidentStatus.DISPATCHED,
                        IncidentStatus.ASSIGNED
                );
            }

            if (responderUpdated) {
                restoreResponder(
                        responderId,
                        ResponderStatus.ON_DUTY,
                        ResponderStatus.ASSIGNED
                );
            }

            if (resourceUpdated) {
                restoreResource(
                        resourceId,
                        ResourceStatus.ASSIGNED,
                        ResourceStatus.RESERVED
                );
            }

            throw exception;
        }
    }

    // --------------------------------------------------
    // MARK EN ROUTE
    // --------------------------------------------------

    public DispatchAssignment markEnRoute(UUID assignmentId) {

        DispatchAssignment assignment = findAssignment(assignmentId);

        UUID resourceId = assignment.getResourceId();
        UUID incidentId = assignment.getIncidentId();

        boolean resourceUpdated = false;

        try {

            resourceUpdated = resourceRepository.updateStatusIfCurrent(
                    resourceId,
                    ResourceStatus.ASSIGNED,
                    ResourceStatus.EN_ROUTE
            );

            if (!resourceUpdated) {
                throw conflict("Resource is not in ASSIGNED status.");
            }

            boolean incidentUpdated =
                    incidentRepository.updateStatusIfCurrent(
                            incidentId,
                            IncidentStatus.DISPATCHED,
                            IncidentStatus.EN_ROUTE
                    );

            if (!incidentUpdated) {
                throw conflict("Incident is not in DISPATCHED status.");
            }

            return findAssignment(assignmentId);

        } catch (RuntimeException exception) {

            if (resourceUpdated) {
                restoreResource(
                        resourceId,
                        ResourceStatus.EN_ROUTE,
                        ResourceStatus.ASSIGNED
                );
            }

            throw exception;
        }
    }

    // --------------------------------------------------
    // MARK ARRIVAL
    // --------------------------------------------------

    public DispatchAssignment markArrived(UUID assignmentId) {

        DispatchAssignment assignment = findAssignment(assignmentId);

        UUID resourceId = assignment.getResourceId();
        UUID responderId = assignment.getResponderId();
        UUID incidentId = assignment.getIncidentId();

        boolean resourceUpdated = false;
        boolean responderUpdated = false;

        try {

            resourceUpdated = resourceRepository.updateStatusIfCurrent(
                    resourceId,
                    ResourceStatus.EN_ROUTE,
                    ResourceStatus.ON_SCENE
            );

            if (!resourceUpdated) {
                throw conflict("Resource is not in EN_ROUTE status.");
            }

            responderUpdated = responderRepository.updateStatusIfCurrent(
                    responderId,
                    ResponderStatus.ON_DUTY,
                    ResponderStatus.BUSY
            );

            if (!responderUpdated) {
                throw conflict("Responder is not in ON_DUTY status.");
            }

            boolean incidentUpdated =
                    incidentRepository.updateStatusIfCurrent(
                            incidentId,
                            IncidentStatus.EN_ROUTE,
                            IncidentStatus.ON_SCENE
                    );

            if (!incidentUpdated) {
                throw conflict("Incident is not in EN_ROUTE status.");
            }

            return findAssignment(assignmentId);

        } catch (RuntimeException exception) {

            if (responderUpdated) {
                restoreResponder(
                        responderId,
                        ResponderStatus.BUSY,
                        ResponderStatus.ON_DUTY
                );
            }

            if (resourceUpdated) {
                restoreResource(
                        resourceId,
                        ResourceStatus.ON_SCENE,
                        ResourceStatus.EN_ROUTE
                );
            }

            throw exception;
        }
    }

    // --------------------------------------------------
    // COMPLETE ASSIGNMENT
    // --------------------------------------------------

    public DispatchAssignment completeAssignment(UUID assignmentId) {

        DispatchAssignment assignment = findAssignment(assignmentId);

        UUID resourceId = assignment.getResourceId();
        UUID responderId = assignment.getResponderId();
        UUID incidentId = assignment.getIncidentId();

        boolean resourceUpdated = false;
        boolean responderUpdated = false;
        boolean incidentUpdated = false;

        try {

            resourceUpdated = resourceRepository.updateStatusIfCurrent(
                    resourceId,
                    ResourceStatus.ON_SCENE,
                    ResourceStatus.AVAILABLE
            );

            if (!resourceUpdated) {
                throw conflict("Resource is not in ON_SCENE status.");
            }

            responderUpdated = responderRepository.updateStatusIfCurrent(
                    responderId,
                    ResponderStatus.BUSY,
                    ResponderStatus.AVAILABLE
            );

            if (!responderUpdated) {
                throw conflict("Responder is not in BUSY status.");
            }

            incidentUpdated = incidentRepository.updateStatusIfCurrent(
                    incidentId,
                    IncidentStatus.ON_SCENE,
                    IncidentStatus.RESOLVED
            );

            if (!incidentUpdated) {
                throw conflict("Incident is not in ON_SCENE status.");
            }

            boolean assignmentUpdated = assignmentRepository.updateIfStatus(
                    assignmentId,
                    DispatchStatus.DISPATCHED,
                    DispatchAssignment::complete
            );

            if (!assignmentUpdated) {
                throw conflict(
                        "Assignment is no longer in DISPATCHED status."
                );
            }

            return findAssignment(assignmentId);

        } catch (RuntimeException exception) {

            if (incidentUpdated) {
                restoreIncident(
                        incidentId,
                        IncidentStatus.RESOLVED,
                        IncidentStatus.ON_SCENE
                );
            }

            if (responderUpdated) {
                restoreResponder(
                        responderId,
                        ResponderStatus.AVAILABLE,
                        ResponderStatus.BUSY
                );
            }

            if (resourceUpdated) {
                restoreResource(
                        resourceId,
                        ResourceStatus.AVAILABLE,
                        ResourceStatus.ON_SCENE
                );
            }

            throw exception;
        }
    }

    // --------------------------------------------------
    // CANCEL ASSIGNMENT
    // --------------------------------------------------

    public DispatchAssignment cancelAssignment(UUID assignmentId) {

        DispatchAssignment assignment = findAssignment(assignmentId);

        UUID resourceId = assignment.getResourceId();
        UUID responderId = assignment.getResponderId();
        UUID incidentId = assignment.getIncidentId();

        boolean resourceUpdated = false;
        boolean responderUpdated = false;
        boolean incidentUpdated = false;

        try {

            resourceUpdated = resourceRepository.updateStatusIfCurrent(
                    resourceId,
                    ResourceStatus.RESERVED,
                    ResourceStatus.AVAILABLE
            );

            if (!resourceUpdated) {
                throw conflict("Resource is not in RESERVED status.");
            }

            responderUpdated = responderRepository.updateStatusIfCurrent(
                    responderId,
                    ResponderStatus.ASSIGNED,
                    ResponderStatus.AVAILABLE
            );

            if (!responderUpdated) {
                throw conflict("Responder is not in ASSIGNED status.");
            }

            incidentUpdated = incidentRepository.updateStatusIfCurrent(
                    incidentId,
                    IncidentStatus.ASSIGNED,
                    IncidentStatus.TRIAGED
            );

            if (!incidentUpdated) {
                throw conflict("Incident is not in ASSIGNED status.");
            }

            boolean assignmentUpdated = assignmentRepository.updateIfStatus(
                    assignmentId,
                    DispatchStatus.ASSIGNED,
                    DispatchAssignment::cancel
            );

            if (!assignmentUpdated) {
                throw conflict(
                        "Only an ASSIGNED dispatch can be cancelled."
                );
            }

            return findAssignment(assignmentId);

        } catch (RuntimeException exception) {

            if (incidentUpdated) {
                restoreIncident(
                        incidentId,
                        IncidentStatus.TRIAGED,
                        IncidentStatus.ASSIGNED
                );
            }

            if (responderUpdated) {
                restoreResponder(
                        responderId,
                        ResponderStatus.AVAILABLE,
                        ResponderStatus.ASSIGNED
                );
            }

            if (resourceUpdated) {
                restoreResource(
                        resourceId,
                        ResourceStatus.AVAILABLE,
                        ResourceStatus.RESERVED
                );
            }

            throw exception;
        }
    }

    // --------------------------------------------------
    // LOOKUP AND ERROR HELPERS
    // --------------------------------------------------

    private DispatchAssignment findAssignment(UUID assignmentId) {

        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Dispatch assignment not found: " + assignmentId
                ));
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                message
        );
    }

    // --------------------------------------------------
    // COMPENSATING ROLLBACK HELPERS
    // --------------------------------------------------

    private void restoreResource(
            UUID id,
            ResourceStatus expected,
            ResourceStatus replacement
    ) {
        boolean restored = resourceRepository.updateStatusIfCurrent(
                id,
                expected,
                replacement
        );

        if (!restored) {
            log.error(
                    "Could not restore resource {} from {} to {}",
                    id,
                    expected,
                    replacement
            );
        }
    }

    private void restoreResponder(
            UUID id,
            ResponderStatus expected,
            ResponderStatus replacement
    ) {
        boolean restored = responderRepository.updateStatusIfCurrent(
                id,
                expected,
                replacement
        );

        if (!restored) {
            log.error(
                    "Could not restore responder {} from {} to {}",
                    id,
                    expected,
                    replacement
            );
        }
    }

    private void restoreIncident(
            UUID id,
            IncidentStatus expected,
            IncidentStatus replacement
    ) {
        boolean restored = incidentRepository.updateStatusIfCurrent(
                id,
                expected,
                replacement
        );

        if (!restored) {
            log.error(
                    "Could not restore incident {} from {} to {}",
                    id,
                    expected,
                    replacement
            );
        }
    }

    // --------------------------------------------------
    // ASSIGNMENT CREATION ROLLBACK
    // --------------------------------------------------

    private void rollback(
            UUID resourceId,
            UUID responderId,
            boolean resourceReserved,
            boolean responderAssigned,
            DispatchAssignment assignment,
            boolean assignmentSaved
    ) {

        if (assignmentSaved && assignment != null) {
            try {
                assignment.cancel();
                assignmentRepository.save(assignment);

            } catch (RuntimeException exception) {
                log.error(
                        "Failed to cancel dispatch assignment {}",
                        assignment.getId(),
                        exception
                );
            }
        }

        if (responderAssigned) {
            try {
                responderReservationService.releaseResponder(responderId);

            } catch (RuntimeException exception) {
                log.error(
                        "Failed to release responder {}",
                        responderId,
                        exception
                );
            }
        }

        if (resourceReserved) {
            try {
                resourceReservationService.releaseResource(resourceId);

            } catch (RuntimeException exception) {
                log.error(
                        "Failed to release resource {}",
                        resourceId,
                        exception
                );
            }
        }
    }
}
