package be.kdg.realestate.service;

import be.kdg.realestate.domain.Agent;
import be.kdg.realestate.domain.AgentType;
import be.kdg.realestate.domain.exception.RealEstateException;
import be.kdg.realestate.domain.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.AgentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.CacheManager;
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

// Agent queries, validation and create/delete, plus the cached name search and the async CSV import.
@Service
public class AgentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AgentService.class);

    private final AgentRepository agentRepository;
    private final CacheManager cacheManager;

    public AgentService(final AgentRepository agentRepository, final CacheManager cacheManager) {
        this.agentRepository = agentRepository;
        this.cacheManager = cacheManager;
        LOGGER.info("AgentService initialized");
    }

    @Transactional(readOnly = true)
    public List<Agent> getAllAgents() {
        LOGGER.debug("Fetching all agents");
        List<Agent> agents = agentRepository.findAll();
        LOGGER.debug("Retrieved {} agents", agents.size());
        return agents;
    }

    @Transactional(readOnly = true)
    public List<Agent> findAgentsByFilters(String namePart, Integer minExperience) {
        LOGGER.debug("Filtering agents - name: '{}', minExperience: {}", namePart, minExperience);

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

        LOGGER.debug("Found {} agents matching criteria", result.size());
        return result;
    }

    // Cached per query, so repeating the same search doesn't hit the database again.
    @Cacheable(value = "agentSearch", key = "#query")
    @Transactional(readOnly = true)
    public List<Agent> searchAgentsByName(String query) {
        LOGGER.debug("DB hit - searching agents by name: '{}'", query);
        return agentRepository.findByNameContainingIgnoreCase(query == null ? "" : query);
    }

    @Transactional(readOnly = true)
    public Agent getAgentById(int id) {
        LOGGER.debug("Fetching agent by ID: {}", id);
        return agentRepository.findById(id)
                .orElseThrow(() -> {
                    LOGGER.warn("Agent with ID {} not found", id);
                    return new ResourceNotFoundException("Agent", id);
                });
    }

    // Clear the search cache: a new agent can affect the result of any search term.
    @CacheEvict(value = "agentSearch", allEntries = true)
    @Transactional
    public void saveAgent(Agent agent) {
        LOGGER.debug("Saving agent: {} (ID: {})", agent.getName(), agent.getId());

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
        LOGGER.info("Agent saved successfully: {}", agent.getName());
    }

    // Needs its own @CacheEvict: the internal call to saveAgent doesn't trigger saveAgent's.
    @CacheEvict(value = "agentSearch", allEntries = true)
    @Transactional
    public Agent addAgent(Agent agent) {
        saveAgent(agent);   // validates rating/experience and persists
        return agent;       // the same instance now carries its generated id
    }

    @Transactional(readOnly = true)
    public List<Agent> getAgentsByPropertyId(int propertyId) {
        LOGGER.debug("Fetching agents for property ID: {}", propertyId);
        return agentRepository.findByPropertyId(propertyId);
    }

    @CacheEvict(value = "agentSearch", allEntries = true)
    @Transactional
    public void deleteAgent(int id) {
        LOGGER.debug("Attempting to delete agent with ID: {}", id);

        //  JOIN FETCH query loads agents with its property links in one query
        Agent agent = agentRepository.findByIdWithProperties(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agent", id));

        if (!agent.getPropertyAgents().isEmpty()) {
            LOGGER.warn("Cannot delete agent {} - has {} assigned properties", id, agent.getPropertyAgents().size());
            throw new RealEstateException(
                    String.format("Cannot delete agent '%s' - they are managing %d properties. " +
                                    "Please reassign these properties first.",
                            agent.getName(), agent.getPropertyAgents().size()),
                    "AGENT_HAS_PROPERTIES");
        }

        agentRepository.deleteById(id);
        LOGGER.info("Agent with ID {} deleted successfully", id);
    }

    // Runs on a background thread so the upload request returns immediately. The search cache is
    // cleared explicitly at the end, since the self-call to addAgent can't trigger its @CacheEvict.
    @Async
    public void importAgents(InputStream inputStream) {
        LOGGER.info("CSV import started on thread '{}'", Thread.currentThread().getName());

        int created = 0;
        int skipped = 0;

        try (Scanner scanner = new Scanner(inputStream, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {   // blank line or comment
                    continue;
                }

                try {
                    addAgent(parseAgent(line));
                    created++;
                    artificialWaitingTime();   // simulate slow processing (remove in production)
                } catch (Exception e) {
                    skipped++;
                    LOGGER.warn("Skipping invalid line '{}': {}", line, e.getMessage());
                }
            }
        }

        // new agents may match any search term, so clear the whole search cache once
        var cache = cacheManager.getCache("agentSearch");
        if (cache != null) {
            cache.clear();
        }

        LOGGER.info("CSV import finished - {} agents created, {} lines skipped", created, skipped);
    }

    // One agent per line, semicolon-separated:
    // name;agentType;hireDate;yearsExperience;rating;active;photoUrl
    private Agent parseAgent(String line) {
        String[] col = line.split(";", -1);   // -1 keeps a trailing empty photoUrl field
        if (col.length < 6) {
            throw new IllegalArgumentException("expected at least 6 columns, got " + col.length);
        }
        String name = col[0].trim();
        AgentType agentType = AgentType.valueOf(col[1].trim().toUpperCase());
        LocalDate hireDate = LocalDate.parse(col[2].trim());
        int yearsExperience = Integer.parseInt(col[3].trim());
        double rating = Double.parseDouble(col[4].trim());
        boolean active = Boolean.parseBoolean(col[5].trim());
        String photoUrl = col.length > 6 ? col[6].trim() : null;
        return new Agent(0, name, hireDate, yearsExperience, rating, agentType, active, photoUrl);
    }

    private void artificialWaitingTime() {
        try {
            TimeUnit.MILLISECONDS.sleep(ThreadLocalRandom.current().nextInt(1000, 3000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.warn("CSV import sleep interrupted");
        }
    }
}