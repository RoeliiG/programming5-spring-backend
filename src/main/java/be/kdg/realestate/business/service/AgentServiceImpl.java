package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.exception.RealEstateException;
import be.kdg.realestate.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.AgentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AgentServiceImpl implements AgentService {

    private static final Logger logger = LoggerFactory.getLogger(AgentServiceImpl.class);

    private final AgentRepository agentRepository;

    @Autowired
    public AgentServiceImpl(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
        logger.info("AgentServiceImpl initialized");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agent> getAllAgents() {
        logger.debug("Fetching all agents");
        List<Agent> agents = agentRepository.findAll();
        logger.debug("Retrieved {} agents", agents.size());
        return agents;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agent> findAgentsByFilters(String namePart, Integer minExperience) {
        logger.debug("Filtering agents - name: '{}', minExperience: {}", namePart, minExperience);

        if (minExperience != null && minExperience < 0) {
            throw new RealEstateException(
                    "Minimum experience cannot be negative",
                    "INVALID_EXPERIENCE_FILTER");
        }

        List<Agent> result = agentRepository.findAll();
        result = result.stream()
                .filter(agent -> namePart == null || namePart.isEmpty() ||
                        agent.getName().toLowerCase().contains(namePart.toLowerCase()))
                .filter(agent -> minExperience == null ||
                        agent.getYearsExperience() >= minExperience)
                .collect(Collectors.toList());

        logger.debug("Found {} agents matching criteria", result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agent> searchAgentsByName(String query) {
        logger.debug("Searching agents by name: '{}'", query);
        return agentRepository.findByNameContainingIgnoreCase(query == null ? "" : query);
    }

    @Override
    @Transactional(readOnly = true)
    public Agent getAgentById(int id) {
        logger.debug("Fetching agent by ID: {}", id);
        return agentRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Agent with ID {} not found", id);
                    return new ResourceNotFoundException("Agent", id);
                });
    }

    @Override
    @Transactional
    public void saveAgent(Agent agent) {
        logger.debug("Saving agent: {} (ID: {})", agent.getName(), agent.getId());

        if (agent.getRating() < 0 || agent.getRating() > 5) {
            throw new RealEstateException(
                    "Agent rating must be between 0 and 5",
                    "INVALID_AGENT_RATING");
        }
        if (agent.getYearsExperience() < 0) {
            throw new RealEstateException(
                    "Years of experience cannot be negative",
                    "INVALID_AGENT_EXPERIENCE");
        }

        agentRepository.save(agent);
        logger.info("Agent saved successfully: {}", agent.getName());
    }

    @Override
    @Transactional
    public Agent addAgent(Agent agent) {
        saveAgent(agent);   // validates rating/experience and persists
        return agent;       // the same instance now carries its generated id
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agent> getAgentsByPropertyId(int propertyId) {
        logger.debug("Fetching agents for property ID: {}", propertyId);
        return agentRepository.findByPropertyId(propertyId);
    }

    @Override
    @Transactional
    public void deleteAgent(int id) {
        logger.debug("Attempting to delete agent with ID: {}", id);

        //  JOIN FETCH query loads agents with its property links in one query
        Agent agent = agentRepository.findByIdWithProperties(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agent", id));

        if (!agent.getPropertyAgents().isEmpty()) {
            logger.warn("Cannot delete agent {} - has {} assigned properties", id, agent.getPropertyAgents().size());
            throw new RealEstateException(
                    String.format("Cannot delete agent '%s' - they are managing %d properties. " +
                                    "Please reassign these properties first.",
                            agent.getName(), agent.getPropertyAgents().size()),
                    "AGENT_HAS_PROPERTIES");
        }

        agentRepository.deleteById(id);
        logger.info("Agent with ID {} deleted successfully", id);
    }
}