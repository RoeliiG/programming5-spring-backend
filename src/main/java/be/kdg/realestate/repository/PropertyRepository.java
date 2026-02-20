package be.kdg.realestate.repository;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.PropertyType;

import java.util.List;

public interface PropertyRepository {

    List<Property> findAll();

    List<Property> findByType(PropertyType type);

    Property findById(int id);

    void save(Property property);

    void saveAll(List<Property> properties);

    void deleteById(int id);

    List<Property> findByAgentId(int agentId);

    List<Property> findByBuyerId(int buyerId);
}
