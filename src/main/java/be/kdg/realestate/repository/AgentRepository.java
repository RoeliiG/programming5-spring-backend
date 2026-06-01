package be.kdg.realestate.repository;

import be.kdg.realestate.domain.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Agent persistence plus name search and JOIN FETCH queries for the detail and delete paths.
@Repository
public interface AgentRepository extends JpaRepository<Agent, Integer> {

    // Search by (partial, case-insensitive) name. An empty string matches everything.
    List<Agent> findByNameContainingIgnoreCase(String name);

    @Query("SELECT DISTINCT a FROM Agent a JOIN a.propertyAgents pa WHERE pa.id.propertyId = :propertyId")
    List<Agent> findByPropertyId(@Param("propertyId") int propertyId);

    @Query("SELECT a FROM Agent a LEFT JOIN FETCH a.propertyAgents pa LEFT JOIN FETCH pa.property WHERE a.id = :id")
    Optional<Agent> findByIdWithProperties(@Param("id") int id);
}
