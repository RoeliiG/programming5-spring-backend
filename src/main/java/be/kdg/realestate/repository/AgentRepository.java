package be.kdg.realestate.repository;

import be.kdg.realestate.business.domain.Agent;

import java.util.List;

public interface AgentRepository {

    List<Agent> findAll();

    List<Agent> findByNameContaining(String namePart);

    List<Agent> findByMinExperience(int minYears);

    Agent findById(int id);

    void save(Agent agent);

    void saveAll(List<Agent> agents);

    void deleteById(int id);

    List<Agent> findByPropertyId(int propertyId);

}
