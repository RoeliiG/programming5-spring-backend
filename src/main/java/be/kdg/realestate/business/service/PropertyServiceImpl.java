package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.PropertyType;
import be.kdg.realestate.exception.RealEstateException;
import be.kdg.realestate.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.PropertyJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PropertyServiceImpl implements PropertyService {

    private static final Logger logger = LoggerFactory.getLogger(PropertyServiceImpl.class);

    private final PropertyJpaRepository propertyRepository;

    @Autowired
    public PropertyServiceImpl(PropertyJpaRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
        logger.info("PropertyServiceImpl initialized with repository: {}",
                propertyRepository.getClass().getSimpleName());
    }

    @Override
    public List<Property> getAllProperties() {
        logger.debug("Fetching all properties from repository");
        try {
            List<Property> properties = propertyRepository.findAll();
            logger.debug("Retrieved {} properties", properties.size());
            return properties;
        } catch (Exception e) {
            logger.error("Error fetching properties from repository: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public List<Property> getPropertiesByType(PropertyType type) {
        logger.debug("Fetching properties by type: {}", type);
        try {
            List<Property> properties = propertyRepository.findByPropertyType(type);
            logger.debug("Found {} properties of type {}", properties.size(), type);
            return properties;
        } catch (Exception ex) {
            logger.error("Error fetching properties by type {}: {}", type, ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public List<Property> getPropertiesByPriceRange(double minPrice, double maxPrice) {
        logger.debug("Fetching properties with price range: {} - {}", minPrice, maxPrice);

        if (minPrice < 0 || maxPrice < 0) {
            logger.warn("Invalid price range provided: minPrice={}, maxPrice={}", minPrice, maxPrice);
            throw new RealEstateException("Price values cannot be negative", "INVALID_PRICE_RANGE");
        }

        if (minPrice > maxPrice) {
            logger.warn("Invalid price range: minimum price ({}) is greater than maximum price ({})",
                    minPrice, maxPrice);
            throw new RealEstateException(
                    "Minimum price cannot be greater than maximum price",
                    "INVALID_PRICE_RANGE");
        }

        try {
            List<Property> properties = propertyRepository.findPropertiesInPriceRange(minPrice, maxPrice);

            logger.debug("Found {} properties in price range", properties.size());
            return properties;
        } catch (Exception ex) {
            logger.error("Error fetching properties by price range: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public Property getPropertyById(int id) {
        logger.debug("Fetching property by ID: {}", id);

        try {
            Property property = propertyRepository.findById(id).orElse(null);

            if (property == null) {
                logger.warn("Property with ID {} not found", id);
                throw new ResourceNotFoundException("Property", id);
            }

            logger.debug("Found property: {}", property.getTitle());
            return property;
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error("Error fetching property by ID {}: {}", id, ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    @Transactional
    public void saveProperty(Property property) {
        logger.debug("Saving property: {} (ID: {})", property.getTitle(), property.getId());

        try {
            if (property.getPrice() <= 0) {
                logger.warn("Attempted to save property with invalid price: {}", property.getPrice());
                throw new RealEstateException(
                        "Property price must be greater than zero",
                        "INVALID_PROPERTY_PRICE");
            }

            if (property.getSizeSqM() <= 0) {
                logger.warn("Attempted to save property with invalid size: {}", property.getSizeSqM());
                throw new RealEstateException(
                        "Property size must be greater than zero",
                        "INVALID_PROPERTY_SIZE");
            }

            propertyRepository.save(property);
            logger.info("Property saved successfully: {}", property.getTitle());
        } catch (RealEstateException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error("Error saving property {}: {}", property.getTitle(), ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public List<Property> getPropertiesByAgentId(int agentId) {
        logger.debug("Fetching properties for agent ID: {}", agentId);
        try {
            return propertyRepository.findPropertiesByAgentId(agentId);
        } catch (Exception ex) {
            logger.error("Error fetching properties for agent {}: {}", agentId, ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public List<Property> getPropertiesByBuyerId(int buyerId) {
        logger.debug("Fetching properties for buyer ID: {}", buyerId);
        try {
            return propertyRepository.findPropertiesByBuyerId(buyerId);
        } catch (Exception ex) {
            logger.error("Error fetching properties for buyer {}: {}", buyerId, ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    @Transactional
    public void deleteProperty(int id) {
        logger.debug("Attempting to delete property with ID: {}", id);

        try {
            Property property = propertyRepository.findById(id).orElse(null);
            if (property == null) {
                logger.warn("Cannot delete - Property with ID {} not found", id);
                throw new ResourceNotFoundException("Property", id);
            }

            if (!property.getBuyers().isEmpty()) {
                logger.warn("Cannot delete property {} - has {} interested buyers",
                        id, property.getBuyers().size());
                throw new RealEstateException(
                        String.format("Cannot delete property '%s' - there are %d interested buyers. " +
                                        "Please remove buyer associations first.",
                                property.getTitle(), property.getBuyers().size()),
                        "PROPERTY_HAS_BUYERS");
            }

            propertyRepository.deleteById(id);
            logger.info("Property with ID {} deleted successfully", id);
        } catch (Exception ex) {
            logger.error("Error deleting property with ID {}: {}", id, ex.getMessage(), ex);
            throw ex;
        }
    }
}
