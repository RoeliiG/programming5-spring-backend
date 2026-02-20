package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.PropertyType;

import java.util.List;

public interface PropertyService {

    List<Property> getAllProperties();

    List<Property> getPropertiesByType(PropertyType type);

    List<Property> getPropertiesByPriceRange(double minPrice, double maxPrice);

    Property getPropertyById(int id);

    void saveProperty(Property property);

    List<Property> getPropertiesByAgentId(int agentId);

    List<Property> getPropertiesByBuyerId(int buyerId);

    void deleteProperty(int id);
}