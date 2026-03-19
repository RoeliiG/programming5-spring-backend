package be.kdg.realestate.repository;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.PropertyType;

import java.util.List;
import java.util.Optional;

public interface PropertyRepository {

    List<Property> findAll();

    List<Property> findByType(PropertyType type);

    List<Property> findAvailableLuxuryProperties();

    List<Property> findByPriceGreaterThanAndAvailableTrue(double minPrice);

    List<Property> findByPropertyTypeAndAvailableTrue(PropertyType type);

    List<Property> findByPriceRange(double minPrice, double maxPrice);

    Property findById(int id);

    Optional<Property> findByIdWithBuyers(int id);

    Optional<Property> findByIdWithOwner(int id);

    void save(Property property);

    void saveAll(List<Property> properties);

    void deleteById(int id);

    List<Property> findByAgentId(int agentId);

    List<Property> findByBuyerId(int buyerId);
}