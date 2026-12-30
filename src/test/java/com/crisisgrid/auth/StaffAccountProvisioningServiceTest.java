
package com.crisisgrid.auth;

import com.crisisgrid.auth.controller.dto.CreateStaffAccountRequest;
import com.crisisgrid.auth.domain.UserRole;
import com.crisisgrid.auth.service.StaffAccountProvisioningService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class StaffAccountProvisioningConcurrencyIntegrationTest {

    @Autowired
    private StaffAccountProvisioningService provisioningService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void concurrentRequestsShouldCreateOnlyOneResponderAccount()
            throws Exception {

        UUID responderId = UUID.randomUUID();
        Timestamp now = Timestamp.from(Instant.now());

        String emailOne = "concurrent-responder-one-" + UUID.randomUUID()
                + "@crisisgrid.test";
        String emailTwo = "concurrent-responder-two-" + UUID.randomUUID()
                + "@crisisgrid.test";

        jdbcTemplate.update(
                """
                INSERT INTO responders (
                    id, name, type, contact_number,
                    status, created_at, updated_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                responderId,
                "Concurrency Test Responder",
                "FIREFIGHTER",
                "9876543210",
                "AVAILABLE",
                now,
                now
        );

        try {
            assertOnlyOneRequestSucceeds(
                    UserRole.RESPONDER,
                    responderId,
                    emailOne,
                    emailTwo
            );

            Integer linkedAccounts = jdbcTemplate.queryForObject(
                    """
                    SELECT COUNT(*)
                    FROM user_accounts
                    WHERE id = (
                        SELECT user_account_id
                        FROM responders
                        WHERE id = ?
                    )
                    """,
                    Integer.class,
                    responderId
            );

            assertEquals(1, linkedAccounts);

            Integer createdAccounts = countAccounts(emailOne, emailTwo);
            assertEquals(1, createdAccounts);

        } finally {
            jdbcTemplate.update(
                    """
                    DELETE FROM user_accounts
                    WHERE email IN (?, ?)
                    """,
                    emailOne,
                    emailTwo
            );

            jdbcTemplate.update(
                    "DELETE FROM responders WHERE id = ?",
                    responderId
            );
        }
    }

    @Test
    void concurrentRequestsShouldCreateOnlyOneHospitalStaffAccount()
            throws Exception {

        UUID hospitalId = UUID.randomUUID();
        Timestamp now = Timestamp.from(Instant.now());

        String emailOne = "concurrent-hospital-one-" + UUID.randomUUID()
                + "@crisisgrid.test";
        String emailTwo = "concurrent-hospital-two-" + UUID.randomUUID()
                + "@crisisgrid.test";

        jdbcTemplate.update(
                """
                INSERT INTO hospitals (
                    id, name, address, contact_number,
                    latitude, longitude, total_beds, available_beds,
                    emergency_beds, available_emergency_beds,
                    status, created_at, updated_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                hospitalId,
                "Concurrency Test Hospital",
                "Nagpur",
                "9876543210",
                21.1458,
                79.0882,
                100,
                80,
                20,
                15,
                "AVAILABLE",
                now,
                now
        );

        try {
            assertOnlyOneRequestSucceeds(
                    UserRole.HOSPITAL_STAFF,
                    hospitalId,
                    emailOne,
                    emailTwo
            );

            Integer linkedAccounts = jdbcTemplate.queryForObject(
                    """
                    SELECT COUNT(*)
                    FROM user_accounts
                    WHERE id = (
                        SELECT user_account_id
                        FROM hospitals
                        WHERE id = ?
                    )
                    """,
                    Integer.class,
                    hospitalId
            );

            assertEquals(1, linkedAccounts);

            Integer createdAccounts = countAccounts(emailOne, emailTwo);
            assertEquals(1, createdAccounts);

        } finally {
            jdbcTemplate.update(
                    """
                    DELETE FROM user_accounts
                    WHERE email IN (?, ?)
                    """,
                    emailOne,
                    emailTwo
            );

            jdbcTemplate.update(
                    "DELETE FROM hospitals WHERE id = ?",
                    hospitalId
            );
        }
    }

    private void assertOnlyOneRequestSucceeds(
            UserRole role,
            UUID staffRecordId,
            String emailOne,
            String emailTwo
    ) throws Exception {

        CountDownLatch startSignal = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<Boolean> first = executor.submit(() -> {
                startSignal.await();

                return attemptProvisioning(
                        role,
                        staffRecordId,
                        emailOne
                );
            });

            Future<Boolean> second = executor.submit(() -> {
                startSignal.await();

                return attemptProvisioning(
                        role,
                        staffRecordId,
                        emailTwo
                );
            });

            startSignal.countDown();

            boolean firstSucceeded = first.get();
            boolean secondSucceeded = second.get();

            assertNotEquals(
                    firstSucceeded,
                    secondSucceeded,
                    "Exactly one provisioning request must succeed."
            );

        } finally {
            executor.shutdownNow();
        }
    }

    private boolean attemptProvisioning(
            UserRole role,
            UUID staffRecordId,
            String email
    ) {
        try {
            provisioningService.createStaffAccount(
                    new CreateStaffAccountRequest(
                            email,
                            "strong-password-123",
                            role,
                            staffRecordId
                    )
            );

            return true;

        } catch (IllegalStateException exception) {
            return false;
        }
    }

    private Integer countAccounts(String emailOne, String emailTwo) {
        return jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM user_accounts
                WHERE email IN (?, ?)
                """,
                Integer.class,
                emailOne,
                emailTwo
        );
    }
}
