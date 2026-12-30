package com.crisisgrid.auth;

import com.crisisgrid.dispatch.domain.DispatchAssignment;
import com.crisisgrid.dispatch.repository.DispatchAssignmentRepository;
import com.crisisgrid.dispatch.service.DispatchAssignmentOwnershipService;
import com.crisisgrid.responder.persistence.ResponderJpaEntity;
import com.crisisgrid.responder.persistence.SpringDataResponderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DispatchAssignmentOwnershipServiceTest {

    @Mock
    private DispatchAssignmentRepository assignmentRepository;

    @Mock
    private SpringDataResponderRepository responderRepository;

    @InjectMocks
    private DispatchAssignmentOwnershipService ownershipService;

    @Test
    void shouldAllowResponderToAccessOwnAssignment() {
        UUID accountId = UUID.randomUUID();
        UUID responderId = UUID.randomUUID();

        ResponderJpaEntity responder =
                org.mockito.Mockito.mock(ResponderJpaEntity.class);

        when(responder.getId()).thenReturn(responderId);
        when(responderRepository.findByUserAccountId(accountId))
                .thenReturn(Optional.of(responder));

        DispatchAssignment assignment = DispatchAssignment.assign(
                UUID.randomUUID(),
                UUID.randomUUID(),
                responderId
        );

        when(assignmentRepository.findById(assignment.getId()))
                .thenReturn(Optional.of(assignment));

        DispatchAssignment result =
                ownershipService.getAssignmentForResponder(
                        assignment.getId(),
                        accountId
                );

        assertSame(assignment, result);
    }

    @Test
    void shouldRejectResponderAccessingAnotherRespondersAssignment() {
        UUID accountId = UUID.randomUUID();

        ResponderJpaEntity responder =
                org.mockito.Mockito.mock(ResponderJpaEntity.class);

        when(responder.getId()).thenReturn(UUID.randomUUID());
        when(responderRepository.findByUserAccountId(accountId))
                .thenReturn(Optional.of(responder));

        DispatchAssignment assignment = DispatchAssignment.assign(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID()
        );

        when(assignmentRepository.findById(assignment.getId()))
                .thenReturn(Optional.of(assignment));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> ownershipService.getAssignmentForResponder(
                        assignment.getId(),
                        accountId
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void shouldRejectAccountWithoutLinkedResponderProfile() {
        UUID accountId = UUID.randomUUID();

        when(responderRepository.findByUserAccountId(accountId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> ownershipService.getAssignmentForResponder(
                        UUID.randomUUID(),
                        accountId
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void shouldReturnNotFoundWhenAssignmentDoesNotExist() {
        UUID accountId = UUID.randomUUID();
        UUID responderId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();

        ResponderJpaEntity responder =
                org.mockito.Mockito.mock(ResponderJpaEntity.class);

        when(responder.getId()).thenReturn(responderId);
        when(responderRepository.findByUserAccountId(accountId))
                .thenReturn(Optional.of(responder));

        when(assignmentRepository.findById(assignmentId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> ownershipService.getAssignmentForResponder(
                        assignmentId,
                        accountId
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}