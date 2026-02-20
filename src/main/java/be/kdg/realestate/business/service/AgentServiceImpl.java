package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.exception.RealEstateException;
import be.kdg.realestate.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.springDataJpa.AgentJpaRepository;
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

    private final AgentJpaRepository agentRepository;

    @Autowired
    public AgentServiceImpl(AgentJpaRepository agentRepository) {
        this.agentRepository = agentRepository;
        logger.info("AgentServiceImpl initialized with repository: {}",
                agentRepository.getClass().getSimpleName());
    }

    @Override
    public List<Agent> getAllAgents() {
        logger.debug("Fetching all agents from repository");
        try {
            List<Agent> agents = agentRepository.findAll();
            logger.debug("Retrieved {} agents", agents.size());
            return agents;
        } catch (Exception ex) {
            logger.error("Error fetching all agents: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public List<Agent> findAgentsByFilters(String namePart, Integer minExperience) {
        logger.debug("Filtering agents - name: '{}', minExperience: {}", namePart, minExperience);

        if (minExperience != null && minExperience < 0) {
            logger.warn("Invalid minimum experience provided: {}", minExperience);
            throw new RealEstateException(
                    "Minimum experience cannot be negative",
                    "INVALID_EXPERIENCE_FILTER");
        }

        try {
            List<Agent> result = agentRepository.findAll();
            result = result.stream()
                    .filter(agent -> namePart == null || namePart.isEmpty() ||
                            agent.getName().toLowerCase().contains(namePart.toLowerCase()))
                    .filter(agent -> minExperience == null ||
                            agent.getYearsExperience() >= minExperience)
                    .collect(Collectors.toList());

            logger.debug("Found {} agents matching criteria", result.size());
            return result;
        } catch (Exception ex) {
            logger.error("Error filtering agents: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public Agent getAgentById(int id) {
        logger.debug("Fetching agent by ID: {}", id);

        try {
            Agent agent = agentRepository.findById(id).orElse(null);

            if (agent == null) {
                logger.warn("Agent with ID {} not found", id);
                throw new ResourceNotFoundException("Agent", id);
            }

            logger.debug("Found agent: {}", agent.getName());
            return agent;
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error("Error fetching agent by ID {}: {}", id, ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    @Transactional
    public void saveAgent(Agent agent) {
        logger.debug("Saving agent: {} (ID: {})", agent.getName(), agent.getId());

        try {
            if (agent.getRating() < 0 || agent.getRating() > 5) {
                logger.warn("Attempted to save agent with invalid rating: {}", agent.getRating());
                throw new RealEstateException(
                        "Agent rating must be between 0 and 5",
                        "INVALID_AGENT_RATING");
            }

            if (agent.getYearsExperience() < 0) {
                logger.warn("Attempted to save agent with negative experience: {}",
                        agent.getYearsExperience());
                throw new RealEstateException(
                        "Years of experience cannot be negative",
                        "INVALID_AGENT_EXPERIENCE");
            }

            agentRepository.save(agent);
            logger.info("Agent saved successfully: {}", agent.getName());
        } catch (RealEstateException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error("Error saving agent {}: {}", agent.getName(), ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public List<Agent> getAgentsByPropertyId(int propertyId) {
        logger.debug("Fetching agents for property ID: {}", propertyId);
        try {
            return agentRepository.findAgentsByPropertyId(propertyId);
        } catch (Exception ex) {
            logger.error("Error fetching agents for property {}: {}", propertyId, ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    @Transactional
    public void deleteAgent(int id) {
        logger.debug("Attempting to delete agent with ID: {}", id);

        try {
            Agent agent = agentRepository.findById(id).orElse(null);
            if (agent == null) {
                logger.warn("Cannot delete - Agent with ID {} not found", id);
                throw new ResourceNotFoundException("Agent", id);
            }

            if (!agent.getProperties().isEmpty()) {
                logger.warn("Cannot delete agent {} - has {} assigned properties",
                        id, agent.getProperties().size());
                throw new RealEstateException(
                        String.format("Cannot delete agent '%s' - they are managing %d properties. " +
                                        "Please reassign these properties first.",
                                agent.getName(), agent.getProperties().size()),
                        "AGENT_HAS_PROPERTIES");
            }

            agentRepository.deleteById(id);
            logger.info("Agent with ID {} deleted successfully", id);
        } catch (Exception ex) {
            logger.error("Error deleting agent with ID {}: {}", id, ex.getMessage(), ex);
            throw ex;
        }
    }
}