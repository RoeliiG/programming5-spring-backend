package be.kdg.realestate.business.service;

import be.kdg.realestate.TestHelper;
import be.kdg.realestate.business.domain.AppUser;
import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.Role;
import be.kdg.realestate.exception.RealEstateException;
import be.kdg.realestate.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.PropertyRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for the two richest service methods: deleteProperty and updateProperty.
 * They exercise the service logic together with the real repository layer and database.
 */
@SpringBootTest
@ActiveProfiles("test")
class PropertyServiceIntegrationTest {

    @Autowired
    private PropertyService sut;
    @Autowired
    private PropertyRepository propertyRepository;
    @Autowired
    private TestHelper testHelper;

    private AppUser admin;
    private AppUser owner;
    private AppUser otherAgent;

    @BeforeEach
    void createUsers() {
        admin = testHelper.user("admin-user", Role.ADMIN);
        owner = testHelper.user("owner-user", Role.AGENT);
        otherAgent = testHelper.user("other-agent", Role.AGENT);
    }

    // ---- deleteProperty ----

    @Test
    void ownerCanDeleteOwnProperty() {
        Property property = testHelper.property("Owned House", owner);

        sut.deleteProperty(property.getId(), owner);

        assertTrue(propertyRepository.findById(property.getId()).isEmpty());
    }

    @Test
    void adminCanDeleteAnyProperty() {
        Property property = testHelper.property("Someone Else's House", owner);

        sut.deleteProperty(property.getId(), admin);

        assertTrue(propertyRepository.findById(property.getId()).isEmpty());
    }

    @Test
    void anotherAgentCannotDeleteSomeoneElsesProperty() {
        Property property = testHelper.property("Owned House", owner);

        assertThrows(AccessDeniedException.class,
                () -> sut.deleteProperty(property.getId(), otherAgent));
        assertTrue(propertyRepository.findById(property.getId()).isPresent());
    }

    @Test
    void cannotDeletePropertyThatStillHasBuyers() {
        Buyer buyer = testHelper.buyer("Interested Buyer");
        Property property = testHelper.propertyWithBuyer("House With Buyer", owner, buyer);

        assertThrows(RealEstateException.class,
                () -> sut.deleteProperty(property.getId(), owner));
        assertTrue(propertyRepository.findById(property.getId()).isPresent());
    }

    @Test
    void deletingUnknownPropertyThrowsNotFound() {
        assertThrows(ResourceNotFoundException.class,
                () -> sut.deleteProperty(999999, admin));
    }

    // ---- updateProperty ----

    @Test
    void ownerCanUpdateThePrice() {
        Property property = testHelper.property("To Update", owner);

        Property updated = sut.updateProperty(property.getId(),
                null, 450000.0, null, null, null, owner);

        assertEquals(450000.0, updated.getPrice());
        assertEquals("To Update", updated.getTitle());
    }

    @Test
    void anotherAgentCannotUpdateSomeoneElsesProperty() {
        Property property = testHelper.property("To Update", owner);

        assertThrows(AccessDeniedException.class,
                () -> sut.updateProperty(property.getId(),
                        "Hacked", null, null, null, null, otherAgent));
    }

    @Test
    void updatingWithANonPositivePriceThrows() {
        Property property = testHelper.property("To Update", owner);

        assertThrows(RealEstateException.class,
                () -> sut.updateProperty(property.getId(),
                        null, -1.0, null, null, null, owner));
    }

    @Test
    void partialUpdateOnlyChangesTheProvidedFields() {
        Property property = testHelper.property("Original Title", owner);
        double originalPrice = property.getPrice();

        sut.updateProperty(property.getId(), "New Title", null, null, null, null, owner);

        Property reloaded = propertyRepository.findById(property.getId()).orElseThrow();
        assertEquals("New Title", reloaded.getTitle());
        assertEquals(originalPrice, reloaded.getPrice());
    }

    @AfterEach
    void cleanup() {
        testHelper.cleanup();
    }
}
