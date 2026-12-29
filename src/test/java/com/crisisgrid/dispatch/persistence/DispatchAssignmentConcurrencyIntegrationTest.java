
package com.crisisgrid.dispatch.persistence;

import com.crisisgrid.dispatch.service.DispatchAssignmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class DispatchAssignmentTransactionIntegrationTest {

    @Autowired
    private DispatchAssignmentService dispatchAssignmentService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldRollbackResourceUpdateWhenResponderUpdateFails() {

        UUID incidentId = UUID.randomUUID();
        UUID resourceId = UUID.randomUUID();
        UUID responderId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();

        Timestamp now = Timestamp.from(Instant.now());

        try {
            jdbcTemplate.update(
                    """
                    INSERT INTO incidents (
                        id, description, incident_type, people_affected,
                        latitude, longitude, status, created_at, updated_at
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    incidentId,
                    "Transaction rollback test",
                    "FIRE",
                    2,
                    21.1458,
                    79.0882,
                    "ASSIGNED",
                    now,
                    now
            );

            jdbcTemplate.update(
                    """
                    INSERT INTO resources (
                        id, name, type, latitude, longitude,
                        status, created_at, updated_at
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    resourceId,
                    "Rollback Test Fire Truck",
                    "FIRE_TRUCK",
                    21.1458,
                    79.0882,
                    "RESERVED",
                    now,
                    now
            );

            jdbcTemplate.update(
                    """
                    INSERT INTO responders (
                        id, name, type, contact_number,
                        status, created_at, updated_at
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """,
                    responderId,
                    "Rollback Test Responder",
                    "FIREFIGHTER",
                    "9876543210",
                    "AVAILABLE",
                    now,
                    now
            );

            jdbcTemplate.update(
                    """
                    INSERT INTO dispatch_assignments (
                        id, incident_id, resource_id, responder_id,
                        status, assigned_at, updated_at
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """,
                    assignmentId,
                    incidentId,
                    resourceId,
                    responderId,
                    "ASSIGNED",
                    now,
                    now
            );

            assertThrows(
                    ResponseStatusException.class,
                    () -> dispatchAssignmentService.dispatchAssignment(
                            assignmentId
                    )
            );

            assertEquals(
                    "RESERVED",
                    readStatus("resources", resourceId)
            );

            assertEquals(
                    "AVAILABLE",
                    readStatus("responders", responderId)
            );

            assertEquals(
                    "ASSIGNED",
                    readStatus("incidents", incidentId)
            );

            assertEquals(
                    "ASSIGNED",
                    readStatus("dispatch_assignments", assignmentId)
            );

        } finally {
            jdbcTemplate.update(
                    "DELETE FROM dispatch_assignments WHERE id = ?",
                    assignmentId
            );

            jdbcTemplate.update(
                    "DELETE FROM incidents WHERE id = ?",
                    incidentId
            );

            jdbcTemplate.update(
                    "DELETE FROM resources WHERE id = ?",
                    resourceId
            );

            jdbcTemplate.update(
                    "DELETE FROM responders WHERE id = ?",
                    responderId
            );
        }
    }

    private String readStatus(String tableName, UUID id) {
        return jdbcTemplate.queryForObject(
                "SELECT status FROM " + tableName + " WHERE id = ?",
                String.class,
                id
        );
    }
}
