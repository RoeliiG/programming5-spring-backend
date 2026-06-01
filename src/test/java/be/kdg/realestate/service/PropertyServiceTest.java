package be.kdg.realestate.service;

import be.kdg.realestate.domain.*;
import be.kdg.realestate.domain.BuyerType;
import be.kdg.realestate.domain.PropertyType;
import be.kdg.realestate.domain.Role;
import be.kdg.realestate.domain.PropertyBuyer;
import be.kdg.realestate.domain.exception.RealEstateException;
import be.kdg.realestate.domain.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.AgentRepository;
import be.kdg.realestate.repository.BuyerRepository;
import be.kdg.realestate.repository.PropertyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PropertyServiceTest {

    @Mock
    private PropertyRepository propertyRepository;
    @Mock
    private AgentRepository agentRepository;
    @Mock
    private BuyerRepository buyerRepository;

    private PropertyService propertyService;

    @BeforeEach
    void setUp() {
        propertyService = new PropertyService(propertyRepository, agentRepository, buyerRepository);
    }

    @Test
    void getPropertiesByPriceRangeThrowsWhenMinPriceIsNegative() {
        assertThrows(RealEstateException.class,
                () -> propertyService.getPropertiesByPriceRange(-1, 1000));
    }

    @Test
    void getPropertiesByPriceRangeThrowsWhenMinPriceGreaterThanMaxPrice() {
        assertThrows(RealEstateException.class,
                () -> propertyService.getPropertiesByPriceRange(2000, 1000));
    }

    @Test
    void getPropertiesByPriceRangeReturnsOnlyMatchingProperties() {
        Property inRange = buildProperty(1, 150000);
        when(propertyRepository.findByPriceRange(100000.0, 250000.0))
                .thenReturn(List.of(inRange));

        List<Property> result = propertyService.getPropertiesByPriceRange(100000, 250000);

        assertEquals(1, result.size());
        assertEquals(inRange, result.get(0));
    }

    @Test
    void getPropertyByIdThrowsWhenPropertyDoesNotExist() {
        when(propertyRepository.findByIdWithOwner(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> propertyService.getPropertyById(99));
    }

    @Test
    void savePropertyThrowsWhenPriceIsZeroOrNegative() {
        Property property = buildProperty(1, 0);

        assertThrows(RealEstateException.class, () -> propertyService.saveProperty(property));
        verify(propertyRepository, never()).save(property);
    }

    @Test
    void savePropertyThrowsWhenSizeIsZeroOrNegative() {
        Property property = new Property(1, "Invalid Size", LocalDate.now(),
                250000, 0, PropertyType.HOUSE, true, "img");

        assertThrows(RealEstateException.class, () -> propertyService.saveProperty(property));
        verify(propertyRepository, never()).save(property);
    }

    @Test
    void deletePropertyThrowsWhenPropertyHasBuyers() {
        Property property = buildProperty(1, 300000);
        Buyer buyer = new Buyer(1, "Buyer", LocalDate.of(1990, 1, 1),
                1, 200000, BuyerType.INDIVIDUAL, true, "img");
        // Simulate a PropertyBuyer link (join entity)
        PropertyBuyer pb = new PropertyBuyer(property, buyer);
        property.getPropertyBuyers().add(pb);

        when(propertyRepository.findByIdWithBuyers(1)).thenReturn(Optional.of(property));

        AppUser admin = buildAdmin();
        assertThrows(RealEstateException.class, () -> propertyService.deleteProperty(1, admin));
        verify(propertyRepository, never()).deleteById(1);
    }

    @Test
    void deletePropertyDeletesWhenPropertyExistsAndHasNoBuyers() {
        Property property = buildProperty(1, 300000);
        when(propertyRepository.findByIdWithBuyers(1)).thenReturn(Optional.of(property));

        propertyService.deleteProperty(1, buildAdmin());

        verify(propertyRepository).deleteById(1);
    }

    private static AppUser buildAdmin() {
        return new AppUser("admin", "hashed", Role.ADMIN);
    }

    private static Property buildProperty(int id, double price) {
        return new Property(id, "Test Property", LocalDate.now(),
                price, 100, PropertyType.HOUSE, true, "img");
    }
}