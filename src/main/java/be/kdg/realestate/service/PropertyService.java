package be.kdg.realestate.service;

import be.kdg.realestate.domain.AppUser;
import be.kdg.realestate.domain.Property;
import be.kdg.realestate.domain.PropertyType;
import be.kdg.realestate.domain.Role;
import be.kdg.realestate.domain.exception.RealEstateException;
import be.kdg.realestate.domain.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.AgentRepository;
import be.kdg.realestate.repository.BuyerRepository;
import be.kdg.realestate.repository.PropertyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Property queries and price-range search, create-with-associations, and owner-or-admin update/delete.
@Service
public class PropertyService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PropertyService.class);

    private final PropertyRepository propertyRepository;
    private final AgentRepository agentRepository;
    private final BuyerRepository buyerRepository;

    // Agents and buyers are linked through their own repositories, not through the other services.
    public PropertyService(PropertyRepository propertyRepository,
                           AgentRepository agentRepository,
                           BuyerRepository buyerRepository) {
        this.propertyRepository = propertyRepository;
        this.agentRepository = agentRepository;
        this.buyerRepository = buyerRepository;
        LOGGER.info("PropertyService initialized");
    }

    @Transactional(readOnly = true)
    public List<Property> getAllProperties() {
        LOGGER.debug("Fetching all properties");
        List<Property> properties = propertyRepository.findAll();
        LOGGER.debug("Retrieved {} properties", properties.size());
        return properties;
    }

    @Transactional(readOnly = true)
    public List<Property> getPropertiesByType(PropertyType type) {
        LOGGER.debug("Fetching properties by type: {}", type);
        return propertyRepository.findByPropertyType(type);
    }

    @Transactional(readOnly = true)
    public List<Property> getPropertiesByPriceRange(double minPrice, double maxPrice) {
        LOGGER.debug("Fetching properties in price range: {} - {}", minPrice, maxPrice);

        if (minPrice < 0 || maxPrice < 0) {
            throw new RealEstateException("Price values cannot be negative", "INVALID_PRICE_RANGE");
        }
        if (minPrice > maxPrice) {
            throw new RealEstateException(
                    "Minimum price cannot be greater than maximum price",
                    "INVALID_PRICE_RANGE");
        }

        List<Property> properties = propertyRepository.findByPriceRange(minPrice, maxPrice);
        LOGGER.debug("Found {} properties in price range", properties.size());
        return properties;
    }

    @Transactional(readOnly = true)
    public List<Property> getAvailableLuxuryProperties() {
        LOGGER.debug("Fetching available luxury properties");
        return propertyRepository.findAvailableLuxuryProperties();
    }

    @Transactional(readOnly = true)
    public List<Property> getPremiumProperties(double minPrice) {
        LOGGER.debug("Fetching premium properties above price {}", minPrice);
        return propertyRepository.findByPriceGreaterThanAndAvailableTrue(minPrice);
    }

    @Transactional(readOnly = true)
    public List<Property> getAvailablePropertiesByType(PropertyType type) {
        LOGGER.debug("Fetching available properties of type: {}", type);
        return propertyRepository.findByPropertyTypeAndAvailableTrue(type);
    }

    @Transactional(readOnly = true)
    public Property getPropertyById(int id) {
        LOGGER.debug("Fetching property by ID: {}", id);
        // Use JOIN FETCH so owner is available after transaction closes
        return propertyRepository.findByIdWithOwner(id)
                .orElseThrow(() -> {
                    LOGGER.warn("Property with ID {} not found", id);
                    return new ResourceNotFoundException("Property", id);
                });
    }

    @Transactional
    public void saveProperty(Property property) {
        LOGGER.debug("Saving property: {} (ID: {})", property.getTitle(), property.getId());

        if (property.getPrice() <= 0) {
            throw new RealEstateException(
                    "Property price must be greater than zero",
                    "INVALID_PROPERTY_PRICE");
        }
        if (property.getSizeSqM() <= 0) {
            throw new RealEstateException(
                    "Property size must be greater than zero",
                    "INVALID_PROPERTY_SIZE");
        }

        propertyRepository.save(property);
        LOGGER.info("Property saved successfully: {}", property.getTitle());
    }

    @Transactional
    public void savePropertyWithAssociations(Property property,
                                             List<Integer> agentIds,
                                             List<Integer> buyerIds,
                                             AppUser owner) {
        // Set the owner before saving
        property.setOwner(owner);

        // Save to get a database generated ID
        saveProperty(property);

        if (agentIds != null) {
            agentIds.forEach(agentId -> {
                var agent = agentRepository.findById(agentId)
                        .orElseThrow(() -> new ResourceNotFoundException("Agent", agentId));
                property.addAgent(agent);
            });
        }
        if (buyerIds != null) {
            buyerIds.forEach(buyerId ->
                    buyerRepository.findById(buyerId).ifPresent(property::addBuyer));
        }

        if ((agentIds != null && !agentIds.isEmpty()) ||
                (buyerIds != null && !buyerIds.isEmpty())) {
            propertyRepository.save(property);
        }
    }

    @Transactional(readOnly = true)
    public List<Property> getPropertiesByAgentId(int agentId) {
        LOGGER.debug("Fetching properties for agent ID: {}", agentId);
        return propertyRepository.findByAgentId(agentId);
    }

    @Transactional(readOnly = true)
    public List<Property> getPropertiesByBuyerId(int buyerId) {
        LOGGER.debug("Fetching properties for buyer ID: {}", buyerId);
        return propertyRepository.findByBuyerId(buyerId);
    }

    @Transactional
    public Property updateProperty(int id, String title, Double price, Integer sizeSqM,
                                   Boolean available, String imageUrl, AppUser requestingUser) {
        LOGGER.debug("Updating property with ID: {}", id);

        Property property = propertyRepository.findByIdWithOwner(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property", id));

        // Ownership check
        checkOwnerOrAdmin(property, requestingUser, "update");

        if (title != null) {
            property.setTitle(title);
        }
        if (price != null) {
            if (price <= 0) {
                throw new RealEstateException("Property price must be greater than zero", "INVALID_PROPERTY_PRICE");
            }
            property.setPrice(price);
        }
        if (sizeSqM != null) {
            if (sizeSqM <= 0) {
                throw new RealEstateException("Property size must be greater than zero", "INVALID_PROPERTY_SIZE");
            }
            property.setSizeSqM(sizeSqM);
        }
        if (available != null) {
            property.setAvailable(available);
        }
        if (imageUrl != null) {
            property.setImageUrl(imageUrl);
        }

        propertyRepository.save(property);
        LOGGER.info("Property with ID {} updated successfully", id);
        return property;
    }

    @Transactional
    public void deleteProperty(int id, AppUser requestingUser) {
        LOGGER.debug("Attempting to delete property with ID: {}", id);

        // JOIN FETCH loads property with buyers and owner
        Property property = propertyRepository.findByIdWithBuyers(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property", id));

        // Ownership check
        checkOwnerOrAdmin(property, requestingUser, "delete");

        if (!property.getPropertyBuyers().isEmpty()) {
            LOGGER.warn("Cannot delete property {} - has {} interested buyers",
                    id, property.getPropertyBuyers().size());
            throw new RealEstateException(
                    String.format("Cannot delete property '%s' - there are %d interested buyers. " +
                                    "Please remove buyer associations first.",
                            property.getTitle(), property.getPropertyBuyers().size()),
                    "PROPERTY_HAS_BUYERS");
        }

        propertyRepository.deleteById(id);
        LOGGER.info("Property with ID {} deleted successfully", id);
    }

    private void checkOwnerOrAdmin(Property property, AppUser requestingUser, String action) {
        if (requestingUser == null) {
            throw new AccessDeniedException("Authentication required to " + action + " a property.");
        }
        if (requestingUser.getRole() == Role.ADMIN) {
            return; // ADMIN can do anything
        }
        AppUser owner = property.getOwner();
        if (owner == null || owner.getId() != requestingUser.getId()) {
            LOGGER.warn("User '{}' attempted to {} property '{}' they do not own",
                    requestingUser.getUsername(), action, property.getId());
            throw new AccessDeniedException(
                    "You can only " + action + " properties that you have listed.");
        }
    }
}
