package be.kdg.realestate.repository;

import be.kdg.realestate.TestHelper;
import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.business.domain.AppUser;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.Role;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class PropertyRepositoryIntegrationTest {

    @Autowired
    private PropertyRepository propertyRepository;
    @Autowired
    private AgentRepository agentRepository;
    @Autowired
    private TestHelper testHelper;

    @Test
    void deletingPropertyRemovesAgentLinksButKeepsTheAgent() {
        // Arrange: a property managed by one agent
        AppUser owner = testHelper.user("owner-agent", Role.AGENT);
        Agent agent = testHelper.agent("Linked Agent");
        Property property = testHelper.propertyWithAgent("Linked House", owner, agent);
        assertEquals(1, agentRepository.findByPropertyId(property.getId()).size());

        // Act
        propertyRepository.deleteById(property.getId());

        // Assert: the property and its join row are gone, the agent itself survives
        assertTrue(propertyRepository.findById(property.getId()).isEmpty());
        assertEquals(0, agentRepository.findByPropertyId(property.getId()).size());
        assertTrue(agentRepository.findById(agent.getId()).isPresent());
    }

    @Test
    void associationsAreLazyWhileJoinFetchEagerlyLoadsTheOwner() {
        // Arrange
        AppUser owner = testHelper.user("owner-lazy", Role.AGENT);
        Property property = testHelper.property("Lazy House", owner);

        // Act: a plain lookup vs. the JOIN FETCH variant
        Property plain = propertyRepository.findById(property.getId()).orElseThrow();
        Property withOwner = propertyRepository.findByIdWithOwner(property.getId()).orElseThrow();

        // Assert: the agents collection stays uninitialised, but the join-fetched owner is loaded
        assertFalse(Hibernate.isInitialized(plain.getPropertyAgents()));
        assertTrue(Hibernate.isInitialized(withOwner.getOwner()));
    }

    @AfterEach
    void cleanup() {
        testHelper.cleanup();
    }
}
