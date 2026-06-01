package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Agent;

import java.io.InputStream;
import java.util.List;

public interface AgentService {

    List<Agent> getAllAgents();

    Agent getAgentById(int id);

    List<Agent> findAgentsByFilters(String namePart, Integer minExperience);

    List<Agent> searchAgentsByName(String query);

    void saveAgent(Agent agent);

    Agent addAgent(Agent agent);

    List<Agent> getAgentsByPropertyId(int propertyId);

    void deleteAgent(int id);

    // Bulk-creates agents from a CSV stream on a background thread.
    void importAgents(InputStream inputStream);
}