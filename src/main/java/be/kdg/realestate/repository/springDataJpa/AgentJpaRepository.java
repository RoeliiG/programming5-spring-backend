package be.kdg.realestate.repository.springDataJpa;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.business.domain.AgentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AgentJpaRepository extends JpaRepository<Agent, Integer> {

    List<Agent> findByNameContainingIgnoreCase(String namePart);

    List<Agent> findByYearsExperienceGreaterThanEqual(int minYears);

    List<Agent> findByAgentTypeAndActiveTrue(AgentType agentType);

    @Query("SELECT a FROM Agent a JOIN a.properties p WHERE p.id = :propertyId")
    List<Agent> findAgentsByPropertyId(@Param("propertyId") int propertyId);

    @Query("SELECT a FROM Agent a WHERE a.rating >= :minRating AND a.active = true ORDER BY a.rating DESC")
    List<Agent> findTopRatedAgents(@Param("minRating") double minRating);
}