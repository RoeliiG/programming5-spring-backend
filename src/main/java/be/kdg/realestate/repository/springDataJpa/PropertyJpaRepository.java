package be.kdg.realestate.repository.springDataJpa;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.PropertyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyJpaRepository extends JpaRepository<Property, Integer> {

    List<Property> findByPropertyType(PropertyType type);

    List<Property> findByPriceGreaterThanAndAvailableTrue(Double price);

    List<Property> findByPropertyTypeAndAvailableTrue(PropertyType type);

    @Query("SELECT p FROM Property p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    List<Property> findPropertiesInPriceRange(@Param("minPrice") Double minPrice,
                                              @Param("maxPrice") Double maxPrice);

    @Query("SELECT DISTINCT p FROM Property p JOIN p.propertyAgents pa WHERE pa.id.agentId = :agentId")
    List<Property> findPropertiesByAgentId(@Param("agentId") int agentId);

    @Query("SELECT DISTINCT p FROM Property p JOIN p.propertyBuyers pb WHERE pb.id.buyerId = :buyerId")
    List<Property> findPropertiesByBuyerId(@Param("buyerId") int buyerId);

    @Query("SELECT p FROM LuxuryProperty p WHERE p.available = true ORDER BY p.price DESC")
    List<Property> findAvailableLuxuryProperties();

    Long countByPropertyType(PropertyType type);

    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.propertyBuyers pb LEFT JOIN FETCH pb.buyer LEFT JOIN FETCH p.owner WHERE p.id = :id")
    Optional<Property> findByIdWithBuyers(@Param("id") int id);

    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.owner WHERE p.id = :id")
    Optional<Property> findByIdWithOwner(@Param("id") int id);
}