
package com.crisisgrid.auth.persistence;

import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.domain.UserRole;
import com.crisisgrid.auth.repository.SpringDataUserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class UserAccountPersistenceIntegrationTest {

    @Autowired
    private SpringDataUserAccountRepository userAccountRepository;

    @Test
    void shouldSaveAndRetrieveUserAccountFromPostgreSQL() {

        UUID userId = UUID.randomUUID();
        String email = "test-" + userId + "@crisisgrid.com";

        Instant now = Instant.now();

        UserAccount userAccount = new UserAccount(
                userId,
                email,
                "$2a$12$testPasswordHash",
                UserRole.OPERATOR,
                true,
                now,
                now
        );

        UserAccountJpaEntity entity =
                new UserAccountJpaEntity(userAccount);

        UserAccountJpaEntity saved =
                userAccountRepository.saveAndFlush(entity);

        assertNotNull(saved);

        UserAccountJpaEntity retrievedById =
                userAccountRepository.findById(userId)
                        .orElseThrow();

        UserAccountJpaEntity retrievedByEmail =
                userAccountRepository.findByEmail(email)
                        .orElseThrow();

        UserAccount retrieved = retrievedById.toDomain();

        assertEquals(userId, retrieved.getId());
        assertEquals(email, retrieved.getEmail());
        assertEquals(
                "$2a$12$testPasswordHash",
                retrieved.getPasswordHash()
        );
        assertEquals(UserRole.OPERATOR, retrieved.getRole());
        assertTrue(retrieved.isEnabled());

        assertEquals(userId, retrievedByEmail.toDomain().getId());

        assertTrue(userAccountRepository.existsByEmail(email));
    }
}
