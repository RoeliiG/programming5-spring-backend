package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.PropertyType;

import java.util.List;

public interface PropertyService {

    List<Property> getAllProperties();

    List<Property> getPropertiesByType(PropertyType type);

    List<Property> getPropertiesByPriceRange(double minPrice, double maxPrice);

    List<Property> getAvailableLuxuryProperties();

    List<Property> getPremiumProperties(double minPrice);

    List<Property> getAvailablePropertiesByType(PropertyType type);

    Property getPropertyById(int id);

    void saveProperty(Property property);

    /**
     * Saves a new property and links it to the given agents and buyers in a single transaction.
     * Keeping association management at the service layer ensures the transactional boundary
     * is correct and the entity IDs are available when building the join records.
     */
    void savePropertyWithAssociations(Property property,
                                      List<Integer> agentIds,
                                      List<Integer> buyerIds,
                                      AgentService agentService,
                                      BuyerService buyerService);

    List<Property> getPropertiesByAgentId(int agentId);

    List<Property> getPropertiesByBuyerId(int buyerId);

    Property updateProperty(int id, String title, Double price, Integer sizeSqM, Boolean available, String imageUrl);

    void deleteProperty(int id);
}