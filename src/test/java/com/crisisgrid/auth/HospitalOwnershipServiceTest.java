
package com.crisisgrid.auth;

import com.crisisgrid.hospital.persistence.HospitalJpaEntity;
import com.crisisgrid.hospital.persistence.SpringDataHospitalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.crisisgrid.hospital.service.HospitalOwnershipService;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HospitalOwnershipServiceTest {

    @Mock
    private SpringDataHospitalRepository hospitalRepository;

    @InjectMocks
    private HospitalOwnershipService ownershipService;

    @Test
    void shouldAllowStaffToAccessOwnHospital() {

        UUID accountId = UUID.randomUUID();
        UUID hospitalId = UUID.randomUUID();

        HospitalJpaEntity hospital =
                org.mockito.Mockito.mock(HospitalJpaEntity.class);

        when(hospital.getId()).thenReturn(hospitalId);

        when(hospitalRepository.findByUserAccountId(accountId))
                .thenReturn(Optional.of(hospital));

        assertDoesNotThrow(() ->
                ownershipService.verifyOwnership(hospitalId, accountId)
        );
    }

    @Test
    void shouldRejectStaffAccessingAnotherHospital() {

        UUID accountId = UUID.randomUUID();
        UUID linkedHospitalId = UUID.randomUUID();
        UUID requestedHospitalId = UUID.randomUUID();

        HospitalJpaEntity hospital =
                org.mockito.Mockito.mock(HospitalJpaEntity.class);

        when(hospital.getId()).thenReturn(linkedHospitalId);

        when(hospitalRepository.findByUserAccountId(accountId))
                .thenReturn(Optional.of(hospital));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> ownershipService.verifyOwnership(
                        requestedHospitalId,
                        accountId
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void shouldRejectAccountWithoutLinkedHospital() {

        UUID accountId = UUID.randomUUID();

        when(hospitalRepository.findByUserAccountId(accountId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> ownershipService.verifyOwnership(
                        UUID.randomUUID(),
                        accountId
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }
}
