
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
            // Arrange: create an ASSIGNED incident.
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

            // Arrange: resource is RESERVED and ready for dispatch.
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

            // Arrange: responder is AVAILABLE, not ASSIGNED.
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

            // Arrange: assignment is ASSIGNED.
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

            // Act: resource update succeeds, responder update fails.
            assertThrows(
                    ResponseStatusException.class,
                    () -> dispatchAssignmentService.dispatchAssignment(
                            assignmentId
                    )
            );

            // Assert: resource update was rolled back.
            assertEquals(
                    "RESERVED",
                    readStatus("resources", resourceId),
                    "Resource status should remain RESERVED after rollback."
            );

            // Assert: responder retains its original status.
            assertEquals(
                    "AVAILABLE",
                    readStatus("responders", responderId),
                    "Responder status should remain AVAILABLE."
            );

            // Assert: incident retains its original status.
            assertEquals(
                    "ASSIGNED",
                    readStatus("incidents", incidentId),
                    "Incident status should remain ASSIGNED."
            );

            // Assert: assignment retains its original status.
            assertEquals(
                    "ASSIGNED",
                    readStatus("dispatch_assignments", assignmentId),
                    "Assignment status should remain ASSIGNED."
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
