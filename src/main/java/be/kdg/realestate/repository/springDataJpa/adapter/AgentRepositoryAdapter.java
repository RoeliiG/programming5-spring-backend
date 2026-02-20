package be.kdg.realestate.repository.springDataJpa.adapter;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.repository.AgentRepository;
import be.kdg.realestate.repository.springDataJpa.AgentJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Slf4j
@Transactional
public class AgentRepositoryAdapter implements AgentRepository {

    private final AgentJpaRepository jpaRepository;

    @Autowired
    public AgentRepositoryAdapter(AgentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agent> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agent> findByNameContaining(String namePart) {
        if (namePart == null || namePart.isEmpty()) {
            return findAll();
        }
        return jpaRepository.findByNameContainingIgnoreCase(namePart);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agent> findByMinExperience(int minYears) {
        return jpaRepository.findByYearsExperienceGreaterThanEqual(minYears);
    }

    @Override
    @Transactional(readOnly = true)
    public Agent findById(int id) {
        return jpaRepository.findById(id).orElse(null);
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
    @Transactional(readOnly = true)
    public List<Agent> findByPropertyId(int propertyId) {
        return jpaRepository.findAgentsByPropertyId(propertyId);
    }
}