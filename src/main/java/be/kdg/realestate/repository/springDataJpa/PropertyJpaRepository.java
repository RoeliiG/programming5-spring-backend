package be.kdg.realestate.repository;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.PropertyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyJpaRepository extends JpaRepository<Property, Integer> {

    List<Property> findByPropertyType(PropertyType type);

    List<Property> findByPriceGreaterThanAndAvailableTrue(Double price);

    List<Property> findByPropertyTypeAndAvailableTrue(PropertyType type);

    @Query("SELECT p FROM Property p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    List<Property> findPropertiesInPriceRange(@Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice);

    @Query("SELECT p FROM Property p JOIN p.agents a WHERE a.id = :agentId")
    List<Property> findPropertiesByAgentId(@Param("agentId") int agentId);

    @Query("SELECT p FROM Property p JOIN p.buyers b WHERE b.id = :buyerId")
    List<Property> findPropertiesByBuyerId(@Param("buyerId") int buyerId);

    @Query("SELECT p FROM LuxuryProperty p WHERE p.available = true ORDER BY p.price DESC")
    List<Property> findAvailableLuxuryProperties();

    Long countByPropertyType(PropertyType type);
}