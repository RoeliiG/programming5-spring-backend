package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.PropertyType;
import be.kdg.realestate.exception.RealEstateException;
import be.kdg.realestate.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.PropertyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PropertyServiceImpl implements PropertyService {

    private static final Logger logger = LoggerFactory.getLogger(PropertyServiceImpl.class);

    private final PropertyRepository propertyRepository;

    @Autowired
    public PropertyServiceImpl(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
        logger.info("PropertyServiceImpl initialized");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Property> getAllProperties() {
        logger.debug("Fetching all properties");
        List<Property> properties = propertyRepository.findAll();
        logger.debug("Retrieved {} properties", properties.size());
        return properties;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Property> getPropertiesByType(PropertyType type) {
        logger.debug("Fetching properties by type: {}", type);
        return propertyRepository.findByType(type);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Property> getPropertiesByPriceRange(double minPrice, double maxPrice) {
        logger.debug("Fetching properties in price range: {} - {}", minPrice, maxPrice);

        if (minPrice < 0 || maxPrice < 0) {
            throw new RealEstateException("Price values cannot be negative", "INVALID_PRICE_RANGE");
        }
        if (minPrice > maxPrice) {
            throw new RealEstateException(
                    "Minimum price cannot be greater than maximum price",
                    "INVALID_PRICE_RANGE");
        }

        List<Property> properties = propertyRepository.findByPriceRange(minPrice, maxPrice);
        logger.debug("Found {} properties in price range", properties.size());
        return properties;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Property> getAvailableLuxuryProperties() {
        logger.debug("Fetching available luxury properties");
        return propertyRepository.findAvailableLuxuryProperties();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Property> getPremiumProperties(double minPrice) {
        logger.debug("Fetching premium properties above price {}", minPrice);
        return propertyRepository.findByPriceGreaterThanAndAvailableTrue(minPrice);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Property> getAvailablePropertiesByType(PropertyType type) {
        logger.debug("Fetching available properties of type: {}", type);
        return propertyRepository.findByPropertyTypeAndAvailableTrue(type);
    }

    @Override
    @Transactional(readOnly = true)
    public Property getPropertyById(int id) {
        logger.debug("Fetching property by ID: {}", id);
        Property property = propertyRepository.findById(id);
        if (property == null) {
            logger.warn("Property with ID {} not found", id);
            throw new ResourceNotFoundException("Property", id);
        }
        return property;
    }

    @Override
    @Transactional
    public void saveProperty(Property property) {
        logger.debug("Saving property: {} (ID: {})", property.getTitle(), property.getId());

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
        logger.info("Property saved successfully: {}", property.getTitle());
    }

    @Override
    @Transactional
    public void savePropertyWithAssociations(Property property,
                                             List<Integer> agentIds,
                                             List<Integer> buyerIds,
                                             AgentService agentService,
                                             BuyerService buyerService) {
        // Save to get a database generated ID
        saveProperty(property);

        if (agentIds != null) {
            agentIds.forEach(agentId -> {
                var agent = agentService.getAgentById(agentId);
                property.addAgent(agent);
            });
        }
        if (buyerIds != null) {
            buyerIds.forEach(buyerId -> {
                var buyer = buyerService.getBuyerById(buyerId);
                if (buyer != null) {
                    property.addBuyer(buyer);
                }
            });
        }

        if ((agentIds != null && !agentIds.isEmpty()) ||
                (buyerIds != null && !buyerIds.isEmpty())) {
            propertyRepository.save(property);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Property> getPropertiesByAgentId(int agentId) {
        logger.debug("Fetching properties for agent ID: {}", agentId);
        return propertyRepository.findByAgentId(agentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Property> getPropertiesByBuyerId(int buyerId) {
        logger.debug("Fetching properties for buyer ID: {}", buyerId);
        return propertyRepository.findByBuyerId(buyerId);
    }

    @Override
    @Transactional
    public Property updateProperty(int id, String title, Double price, Integer sizeSqM, Boolean available, String imageUrl) {
        logger.debug("Updating property with ID: {}", id);

        Property property = propertyRepository.findById(id);
        if (property == null) {
            throw new ResourceNotFoundException("Property", id);
        }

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
        logger.info("Property with ID {} updated successfully", id);
        return property;
    }

    @Override
    @Transactional
    public void deleteProperty(int id) {
        logger.debug("Attempting to delete property with ID: {}", id);

        //  JOIN FETCH loads property with buyers
        Property property = propertyRepository.findByIdWithBuyers(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property", id));

        if (!property.getPropertyBuyers().isEmpty()) {
            logger.warn("Cannot delete property {} - has {} interested buyers",
                    id, property.getPropertyBuyers().size());
            throw new RealEstateException(
                    String.format("Cannot delete property '%s' - there are %d interested buyers. " +
                                    "Please remove buyer associations first.",
                            property.getTitle(), property.getPropertyBuyers().size()),
                    "PROPERTY_HAS_BUYERS");
        }

        propertyRepository.deleteById(id);
        logger.info("Property with ID {} deleted successfully", id);
    }
}