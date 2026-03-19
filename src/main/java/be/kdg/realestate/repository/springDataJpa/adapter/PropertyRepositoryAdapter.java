package be.kdg.realestate.repository.springDataJpa.adapter;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.PropertyType;
import be.kdg.realestate.repository.PropertyRepository;
import be.kdg.realestate.repository.springDataJpa.PropertyJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapter bridging the generic PropertyRepository interface and Spring Data JPA.
 */
@Repository
@Slf4j
public class PropertyRepositoryAdapter implements PropertyRepository {

    private final PropertyJpaRepository propertyJpaRepository;

    @Autowired
    public PropertyRepositoryAdapter(PropertyJpaRepository propertyJpaRepository) {
        this.propertyJpaRepository = propertyJpaRepository;
    }

    @Override
    public List<Property> findAll() {
        return propertyJpaRepository.findAll();
    }

    @Override
    public List<Property> findByType(PropertyType type) {
        return propertyJpaRepository.findByPropertyType(type);
    }

    @Override
    public List<Property> findAvailableLuxuryProperties() {
        return propertyJpaRepository.findAvailableLuxuryProperties();
    }

    @Override
    public List<Property> findByPriceGreaterThanAndAvailableTrue(double minPrice) {
        return propertyJpaRepository.findByPriceGreaterThanAndAvailableTrue(minPrice);
    }

    @Override
    public List<Property> findByPropertyTypeAndAvailableTrue(PropertyType type) {
        return propertyJpaRepository.findByPropertyTypeAndAvailableTrue(type);
    }

    @Override
    public List<Property> findByPriceRange(double minPrice, double maxPrice) {
        return propertyJpaRepository.findPropertiesInPriceRange(minPrice, maxPrice);
    }

    @Override
    public Property findById(int id) {
        return propertyJpaRepository.findById(id).orElse(null);
    }

    @Override
    public Optional<Property> findByIdWithBuyers(int id) {
        return propertyJpaRepository.findByIdWithBuyers(id);
    }

    @Override
    public Optional<Property> findByIdWithOwner(int id) {
        return propertyJpaRepository.findByIdWithOwner(id);
    }

    @Override
    public void save(Property property) {
        propertyJpaRepository.save(property);
    }

    @Override
    public void saveAll(List<Property> properties) {
        propertyJpaRepository.saveAll(properties);
    }

    @Override
    public void deleteById(int id) {
        propertyJpaRepository.deleteById(id);
    }

    @Override
    public List<Property> findByAgentId(int agentId) {
        return propertyJpaRepository.findPropertiesByAgentId(agentId);
    }

    @Override
    public List<Property> findByBuyerId(int buyerId) {
        return propertyJpaRepository.findPropertiesByBuyerId(buyerId);
    }
}