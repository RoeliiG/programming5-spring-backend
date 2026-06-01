package be.kdg.realestate.service;

import be.kdg.realestate.domain.*;
import be.kdg.realestate.domain.AgentType;
import be.kdg.realestate.domain.PropertyType;
import be.kdg.realestate.domain.PropertyAgent;
import be.kdg.realestate.domain.exception.RealEstateException;
import be.kdg.realestate.domain.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.AgentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgentServiceTest {

    @Mock
    private AgentRepository agentRepository;
    @Mock
    private CacheManager cacheManager;

    private AgentService agentService;

    @BeforeEach
    void setUp() {
        agentService = new AgentService(agentRepository, cacheManager);
    }

    @Test
    void findAgentsByFiltersThrowsWhenMinExperienceIsNegative() {
        assertThrows(RealEstateException.class, () -> agentService.findAgentsByFilters("john", -1));
    }

    @Test
    void findAgentsByFiltersMatchesByNameAndExperience() {
        Agent john = buildAgent(1, "John Doe", 6, 4.6);
        Agent jane = buildAgent(2, "Jane Smith", 2, 4.2);
        when(agentRepository.findAll()).thenReturn(List.of(john, jane));

        List<Agent> result = agentService.findAgentsByFilters("john", 5);

        assertEquals(1, result.size());
        assertEquals(john, result.get(0));
    }

    @Test
    void getAgentByIdThrowsWhenAgentDoesNotExist() {
        when(agentRepository.findById(10)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> agentService.getAgentById(10));
    }

    @Test
    void saveAgentThrowsWhenRatingIsOutsideRange() {
        Agent invalid = buildAgent(1, "Invalid", 5, 5.6);

        assertThrows(RealEstateException.class, () -> agentService.saveAgent(invalid));
        verify(agentRepository, never()).save(invalid);
    }

    @Test
    void saveAgentThrowsWhenExperienceIsNegative() {
        Agent invalid = buildAgent(1, "Invalid", -1, 4.0);

        assertThrows(RealEstateException.class, () -> agentService.saveAgent(invalid));
        verify(agentRepository, never()).save(invalid);
    }

    @Test
    void deleteAgentThrowsWhenAgentHasAssignedProperties() {
        Agent agent = buildAgent(1, "John Doe", 6, 4.6);
        // Simulate a PropertyAgent link (join entity)
        Property managedProperty = new Property(1, "Managed", LocalDate.now(),
                300000, 120, PropertyType.HOUSE, true, "img");
        PropertyAgent pa = new PropertyAgent(managedProperty, agent);
        agent.getPropertyAgents().add(pa);

        when(agentRepository.findByIdWithProperties(1)).thenReturn(Optional.of(agent));

        assertThrows(RealEstateException.class, () -> agentService.deleteAgent(1));
        verify(agentRepository, never()).deleteById(1);
    }

    @Test
    void deleteAgentDeletesWhenNoAssignedProperties() {
        Agent agent = buildAgent(1, "John Doe", 6, 4.6);
        when(agentRepository.findByIdWithProperties(1)).thenReturn(Optional.of(agent));

        agentService.deleteAgent(1);

        verify(agentRepository).deleteById(1);
    }

    private static Agent buildAgent(int id, String name, int yearsExperience, double rating) {
        return new Agent(id, name, LocalDate.of(2020, 1, 1), yearsExperience,
                rating, AgentType.SALES, true, "img");
    }
}