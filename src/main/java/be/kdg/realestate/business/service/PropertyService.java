package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.AppUser;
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
     * Saves a new property, links agents/buyers, and records the creator as owner.
     */
    void savePropertyWithAssociations(Property property,
                                      List<Integer> agentIds,
                                      List<Integer> buyerIds,
                                      AgentService agentService,
                                      BuyerService buyerService,
                                      AppUser owner);

    List<Property> getPropertiesByAgentId(int agentId);

    List<Property> getPropertiesByBuyerId(int buyerId);

    /**
     * Partially updates a property. Throws AccessDeniedException if requestingUser is not owner/ADMIN.
     */
    Property updateProperty(int id, String title, Double price, Integer sizeSqM,
                            Boolean available, String imageUrl, AppUser requestingUser);

    /**
     * Deletes a property. Throws AccessDeniedException if requestingUser is not owner/ADMIN.
     */
    void deleteProperty(int id, AppUser requestingUser);
}
