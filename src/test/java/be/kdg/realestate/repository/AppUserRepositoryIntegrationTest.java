package be.kdg.realestate.repository;

import be.kdg.realestate.TestHelper;
import be.kdg.realestate.business.domain.AppUser;
import be.kdg.realestate.business.domain.Enums.Role;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class AppUserRepositoryIntegrationTest {

    @Autowired
    private AppUserRepository appUserRepository;
    @Autowired
    private TestHelper testHelper;

    @Test
    void findByUsernameReturnsTheSavedUser() {
        // Arrange
        testHelper.user("alice", Role.AGENT);

        // Act
        Optional<AppUser> found = appUserRepository.findByUsername("alice");

        // Assert
        assertTrue(found.isPresent());
        assertEquals(Role.AGENT, found.get().getRole());
    }

    @Test
    void findByUsernameReturnsEmptyForUnknownUser() {
        assertTrue(appUserRepository.findByUsername("ghost").isEmpty());
    }

    @Test
    void usernameMustBeUnique() {
        // Arrange: a user already owns the username
        testHelper.user("alice", Role.AGENT);

        // Act + Assert: a second user with the same username violates the unique constraint
        AppUser duplicate = new AppUser("alice", "another-password", Role.BUYER);
        assertThrows(DataIntegrityViolationException.class,
                () -> appUserRepository.saveAndFlush(duplicate));
    }

    @AfterEach
    void cleanup() {
        testHelper.cleanup();
    }
}
