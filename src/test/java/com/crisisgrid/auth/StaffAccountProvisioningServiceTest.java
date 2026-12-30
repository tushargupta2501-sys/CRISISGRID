
package com.crisisgrid.auth;

import com.crisisgrid.auth.controller.dto.CreateStaffAccountRequest;
import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.domain.UserRole;
import com.crisisgrid.auth.persistence.UserAccountJpaEntity;
import com.crisisgrid.auth.repository.SpringDataUserAccountRepository;
import com.crisisgrid.auth.service.StaffAccountProvisioningService;
import com.crisisgrid.hospital.persistence.HospitalJpaEntity;
import com.crisisgrid.hospital.persistence.SpringDataHospitalRepository;
import com.crisisgrid.responder.persistence.ResponderJpaEntity;
import com.crisisgrid.responder.persistence.SpringDataResponderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StaffAccountProvisioningServiceTest {

    private SpringDataUserAccountRepository userAccountRepository;
    private SpringDataResponderRepository responderRepository;
    private SpringDataHospitalRepository hospitalRepository;
    private PasswordEncoder passwordEncoder;

    private StaffAccountProvisioningService service;

    @BeforeEach
    void setUp() {
        userAccountRepository = mock(SpringDataUserAccountRepository.class);
        responderRepository = mock(SpringDataResponderRepository.class);
        hospitalRepository = mock(SpringDataHospitalRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);

        service = new StaffAccountProvisioningService(
                userAccountRepository,
                responderRepository,
                hospitalRepository,
                passwordEncoder
        );
    }

    @Test
    void shouldCreateResponderAccountAndLinkResponderRecord() {
        UUID responderId = UUID.randomUUID();

        CreateStaffAccountRequest request = new CreateStaffAccountRequest(
                "responder@crisisgrid.test",
                "strong-password-123",
                UserRole.RESPONDER,
                responderId
        );

        ResponderJpaEntity responder = mock(ResponderJpaEntity.class);
        UserAccountJpaEntity savedAccount = mock(UserAccountJpaEntity.class);
        UserAccount expectedAccount = mock(UserAccount.class);

        when(userAccountRepository.existsByEmail(
                "responder@crisisgrid.test"
        )).thenReturn(false);

        when(passwordEncoder.encode("strong-password-123"))
                .thenReturn("encoded-password");

        when(userAccountRepository.save(any(UserAccountJpaEntity.class)))
                .thenReturn(savedAccount);

        when(savedAccount.toDomain()).thenReturn(expectedAccount);

        when(responderRepository.findById(responderId))
                .thenReturn(Optional.of(responder));

        when(responder.getUserAccountId()).thenReturn(null);

        UserAccount result = service.createStaffAccount(request);

        assertSame(expectedAccount, result);
        verify(responder).linkToUserAccount(any(UUID.class));
        verify(responderRepository).save(responder);
        verify(hospitalRepository, never()).findById(any());
    }

    @Test
    void shouldCreateHospitalStaffAccountAndLinkHospitalRecord() {
        UUID hospitalId = UUID.randomUUID();

        CreateStaffAccountRequest request = new CreateStaffAccountRequest(
                "hospital@crisisgrid.test",
                "strong-password-123",
                UserRole.HOSPITAL_STAFF,
                hospitalId
        );

        HospitalJpaEntity hospital = mock(HospitalJpaEntity.class);
        UserAccountJpaEntity savedAccount = mock(UserAccountJpaEntity.class);
        UserAccount expectedAccount = mock(UserAccount.class);

        when(userAccountRepository.existsByEmail(
                "hospital@crisisgrid.test"
        )).thenReturn(false);

        when(passwordEncoder.encode("strong-password-123"))
                .thenReturn("encoded-password");

        when(userAccountRepository.save(any(UserAccountJpaEntity.class)))
                .thenReturn(savedAccount);

        when(savedAccount.toDomain()).thenReturn(expectedAccount);

        when(hospitalRepository.findById(hospitalId))
                .thenReturn(Optional.of(hospital));

        when(hospital.getUserAccountId()).thenReturn(null);

        UserAccount result = service.createStaffAccount(request);

        assertSame(expectedAccount, result);
        verify(hospital).linkToUserAccount(any(UUID.class));
        verify(hospitalRepository).save(hospital);
        verify(responderRepository, never()).findById(any());
    }

    @Test
    void shouldRejectUnsupportedStaffRole() {
        CreateStaffAccountRequest request = new CreateStaffAccountRequest(
                "operator@crisisgrid.test",
                "strong-password-123",
                UserRole.OPERATOR,
                UUID.randomUUID()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createStaffAccount(request)
        );

        verifyNoInteractions(
                userAccountRepository,
                responderRepository,
                hospitalRepository,
                passwordEncoder
        );
    }

    @Test
    void shouldRejectDuplicateEmail() {
        CreateStaffAccountRequest request = new CreateStaffAccountRequest(
                "existing@crisisgrid.test",
                "strong-password-123",
                UserRole.RESPONDER,
                UUID.randomUUID()
        );

        when(userAccountRepository.existsByEmail(
                "existing@crisisgrid.test"
        )).thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> service.createStaffAccount(request)
        );

        verify(userAccountRepository, never()).save(any());
        verifyNoInteractions(responderRepository, hospitalRepository);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldRejectResponderAlreadyLinkedToAccount() {
        UUID responderId = UUID.randomUUID();

        CreateStaffAccountRequest request = new CreateStaffAccountRequest(
                "another-responder@crisisgrid.test",
                "strong-password-123",
                UserRole.RESPONDER,
                responderId
        );

        ResponderJpaEntity responder = mock(ResponderJpaEntity.class);

        when(userAccountRepository.existsByEmail(
                "another-responder@crisisgrid.test"
        )).thenReturn(false);

        when(passwordEncoder.encode("strong-password-123"))
                .thenReturn("encoded-password");

        when(responderRepository.findById(responderId))
                .thenReturn(Optional.of(responder));

        when(responder.getUserAccountId())
                .thenReturn(UUID.randomUUID());

        assertThrows(
                IllegalStateException.class,
                () -> service.createStaffAccount(request)
        );

        verify(responderRepository, never()).save(any());
    }
}
