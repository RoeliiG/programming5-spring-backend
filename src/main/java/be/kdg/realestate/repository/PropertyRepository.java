package be.kdg.realestate.repository;

import be.kdg.realestate.domain.Property;
import be.kdg.realestate.domain.PropertyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Property persistence: type/price filters, the agent/buyer links, and JOIN FETCH detail queries.
@Repository
public interface PropertyRepository extends JpaRepository<Property, Integer> {

    List<Property> findByPropertyType(PropertyType type);

    List<Property> findByPriceGreaterThanAndAvailableTrue(double price);

    List<Property> findByPropertyTypeAndAvailableTrue(PropertyType type);

    @Query("SELECT p FROM Property p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    List<Property> findByPriceRange(@Param("minPrice") double minPrice,
                                    @Param("maxPrice") double maxPrice);

    @Query("SELECT DISTINCT p FROM Property p JOIN p.propertyAgents pa WHERE pa.id.agentId = :agentId")
    List<Property> findByAgentId(@Param("agentId") int agentId);

    @Query("SELECT DISTINCT p FROM Property p JOIN p.propertyBuyers pb WHERE pb.id.buyerId = :buyerId")
    List<Property> findByBuyerId(@Param("buyerId") int buyerId);

    @Query("SELECT p FROM LuxuryProperty p WHERE p.available = true ORDER BY p.price DESC")
    List<Property> findAvailableLuxuryProperties();

    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.propertyBuyers pb LEFT JOIN FETCH pb.buyer LEFT JOIN FETCH p.owner WHERE p.id = :id")
    Optional<Property> findByIdWithBuyers(@Param("id") int id);

    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.owner WHERE p.id = :id")
    Optional<Property> findByIdWithOwner(@Param("id") int id);
}
