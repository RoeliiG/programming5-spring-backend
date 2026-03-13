package be.kdg.realestate.repository.springDataJpa;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.business.domain.Enums.AgentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AgentJpaRepository extends JpaRepository<Agent, Integer> {

    List<Agent> findByNameContainingIgnoreCase(String namePart);

    List<Agent> findByYearsExperienceGreaterThanEqual(int minYears);

    List<Agent> findByAgentTypeAndActiveTrue(AgentType agentType);

    @Query("SELECT DISTINCT a FROM Agent a JOIN a.propertyAgents pa WHERE pa.id.propertyId = :propertyId")
    List<Agent> findAgentsByPropertyId(@Param("propertyId") int propertyId);

    @Query("SELECT a FROM Agent a WHERE a.rating >= :minRating AND a.active = true ORDER BY a.rating DESC")
    List<Agent> findTopRatedAgents(@Param("minRating") double minRating);

    @Query("SELECT a FROM Agent a LEFT JOIN FETCH a.propertyAgents pa LEFT JOIN FETCH pa.property WHERE a.id = :id")
    Optional<Agent> findByIdWithProperties(@Param("id") int id);
}