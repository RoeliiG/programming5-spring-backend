package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.business.domain.Enums.AgentType;
import be.kdg.realestate.exception.RealEstateException;
import be.kdg.realestate.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.AgentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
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

    // First call for a given query hits the DB and stores the result under that key in the
    // "agentSearch" cache. Any later call with the same query is served from the cache and the
    // method body (and the DB query) is skipped entirely.
    @Override
    @Cacheable(value = "agentSearch", key = "#query")
    @Transactional(readOnly = true)
    public List<Agent> searchAgentsByName(String query) {
        logger.debug("DB hit - searching agents by name: '{}'", query);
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

    // A new/updated agent can change the result of any search term, so clear the whole
    // "agentSearch" cache. The next search rebuilds it from the DB with fresh data.
    @Override
    @CacheEvict(value = "agentSearch", allEntries = true)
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

    // addAgent calls saveAgent on THIS same bean (self-invocation), which bypasses the Spring
    // proxy - so saveAgent's @CacheEvict does NOT fire here. That is why addAgent needs its own
    // @CacheEvict: the bulk CSV import and the REST controller both go through this method.
    @Override
    @CacheEvict(value = "agentSearch", allEntries = true)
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
    @CacheEvict(value = "agentSearch", allEntries = true)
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

    // @Async runs this on a separate thread (default executor), so the upload controller returns
    // immediately. @CacheEvict clears the search cache once, after the whole import is done.
    // addAgent is called on THIS bean (self-invocation), so its own @CacheEvict/@Transactional do
    // not fire here - that is fine: this method has its own @CacheEvict, and the repository's save
    // is transactional per row.
    @Override
    @Async
    @CacheEvict(value = "agentSearch", allEntries = true)
    public void importAgents(InputStream inputStream) {
        logger.info("CSV import started on thread '{}'", Thread.currentThread().getName());

        int created = 0;
        int failed = 0;
        boolean firstLine = true;

        try (Scanner scanner = new Scanner(inputStream, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (firstLine) {            // skip the header row
                    firstLine = false;
                    continue;
                }
                if (line.isBlank()) {
                    continue;
                }

                try {
                    addAgent(parseAgent(line));
                    created++;
                    artificialWaitingTime();   // simulate slow processing (remove in production)
                } catch (Exception e) {
                    failed++;
                    logger.warn("Skipping invalid CSV line '{}': {}", line, e.getMessage());
                }
            }
        }

        logger.info("CSV import finished - {} agents created, {} lines skipped", created, failed);
    }

    // Expected columns: name,hireDate,yearsExperience,rating,agentType,active,photoUrl
    private Agent parseAgent(String line) {
        String[] f = line.split(",", -1);   // -1 keeps a trailing empty photoUrl field
        if (f.length < 6) {
            throw new IllegalArgumentException("expected at least 6 columns");
        }
        String name = f[0].trim();
        LocalDate hireDate = LocalDate.parse(f[1].trim());
        int yearsExperience = Integer.parseInt(f[2].trim());
        double rating = Double.parseDouble(f[3].trim());
        AgentType agentType = AgentType.valueOf(f[4].trim().toUpperCase());
        boolean active = Boolean.parseBoolean(f[5].trim());
        String photoUrl = f.length > 6 ? f[6].trim() : null;
        return new Agent(0, name, hireDate, yearsExperience, rating, agentType, active, photoUrl);
    }

    private void artificialWaitingTime() {
        try {
            TimeUnit.MILLISECONDS.sleep(ThreadLocalRandom.current().nextInt(1000, 3000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("CSV import sleep interrupted");
        }
    }
}