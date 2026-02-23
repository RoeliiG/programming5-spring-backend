package be.kdg.realestate.repository.springDataJpa.adapter;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.repository.AgentRepository;
import be.kdg.realestate.repository.springDataJpa.AgentJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapter bridging the generic AgentRepository interface and Spring Data JPA.
 */
@Repository
@Slf4j
public class AgentRepositoryAdapter implements AgentRepository {

    private final AgentJpaRepository jpaRepository;

    @Autowired
    public AgentRepositoryAdapter(AgentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Agent> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public List<Agent> findByNameContaining(String namePart) {
        if (namePart == null || namePart.isEmpty()) {
            return findAll();
        }
        return jpaRepository.findByNameContainingIgnoreCase(namePart);
    }

    @Override
    public List<Agent> findByMinExperience(int minYears) {
        return jpaRepository.findByYearsExperienceGreaterThanEqual(minYears);
    }

    @Override
    public Agent findById(int id) {
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public Optional<Agent> findByIdWithProperties(int id) {
        return jpaRepository.findByIdWithProperties(id);
    }

    @Override
    public void save(Agent agent) {
        jpaRepository.save(agent);
    }

    @Override
    public void saveAll(List<Agent> agents) {
        jpaRepository.saveAll(agents);
    }

    @Override
    public void deleteById(int id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public List<Agent> findByPropertyId(int propertyId) {
        return jpaRepository.findAgentsByPropertyId(propertyId);
    }
}