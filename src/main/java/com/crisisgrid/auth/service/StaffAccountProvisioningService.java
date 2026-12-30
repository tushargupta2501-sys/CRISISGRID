
package com.crisisgrid.auth.service;

import com.crisisgrid.auth.controller.dto.CreateStaffAccountRequest;
import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.domain.UserRole;
import com.crisisgrid.auth.persistence.UserAccountJpaEntity;
import com.crisisgrid.auth.repository.SpringDataUserAccountRepository;
import com.crisisgrid.hospital.persistence.HospitalJpaEntity;
import com.crisisgrid.hospital.persistence.SpringDataHospitalRepository;
import com.crisisgrid.responder.persistence.ResponderJpaEntity;
import com.crisisgrid.responder.persistence.SpringDataResponderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class StaffAccountProvisioningService {

    private final SpringDataUserAccountRepository userAccountRepository;
    private final SpringDataResponderRepository responderRepository;
    private final SpringDataHospitalRepository hospitalRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffAccountProvisioningService(
            SpringDataUserAccountRepository userAccountRepository,
            SpringDataResponderRepository responderRepository,
            SpringDataHospitalRepository hospitalRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userAccountRepository = userAccountRepository;
        this.responderRepository = responderRepository;
        this.hospitalRepository = hospitalRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserAccount createStaffAccount(
            CreateStaffAccountRequest request
    ) {
        if (request.role() != UserRole.RESPONDER
                && request.role() != UserRole.HOSPITAL_STAFF) {
            throw new IllegalArgumentException(
                    "Only RESPONDER and HOSPITAL_STAFF accounts "
                            + "can be created through this endpoint."
            );
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Password must not exceed 72 UTF-8 bytes."
            );
        }

        String normalizedEmail =
                request.email().trim().toLowerCase(Locale.ROOT);

        if (userAccountRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException(
                    "An account with this email already exists."
            );
        }

        UUID accountId = UUID.randomUUID();
        Instant now = Instant.now();

        UserAccount account = new UserAccount(
                accountId,
                normalizedEmail,
                passwordEncoder.encode(request.password()),
                request.role(),
                true,
                now,
                now
        );

        UserAccountJpaEntity savedAccount =
                userAccountRepository.save(
                        new UserAccountJpaEntity(account)
                );

        if (request.role() == UserRole.RESPONDER) {
            linkResponder(request.staffRecordId(), accountId);
        } else {
            linkHospital(request.staffRecordId(), accountId);
        }

        return savedAccount.toDomain();
    }

    private void linkResponder(UUID responderId, UUID accountId) {
        ResponderJpaEntity responder = responderRepository
                .findByIdForUpdate(responderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Responder record not found."
                ));

        if (responder.getUserAccountId() != null) {
            throw new IllegalStateException(
                    "This responder is already linked to an account."
            );
        }

        responder.linkToUserAccount(accountId);
        responderRepository.save(responder);
    }

    private void linkHospital(UUID hospitalId, UUID accountId) {
        HospitalJpaEntity hospital = hospitalRepository
                .findByIdForUpdate(hospitalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Hospital record not found."
                ));

        if (hospital.getUserAccountId() != null) {
            throw new IllegalStateException(
                    "This hospital is already linked to an account."
            );
        }

        hospital.linkToUserAccount(accountId);
        hospitalRepository.save(hospital);
    }
}
