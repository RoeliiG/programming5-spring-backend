package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.business.domain.BuyerType;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.PropertyType;
import be.kdg.realestate.exception.RealEstateException;
import be.kdg.realestate.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.PropertyJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PropertyServiceImplTest {

    @Mock
    private PropertyJpaRepository propertyRepository;

    private PropertyServiceImpl propertyService;

    @BeforeEach
    void setUp() {
        propertyService = new PropertyServiceImpl(propertyRepository);
    }

    @Test
    void getPropertiesByPriceRangeThrowsWhenMinPriceIsNegative() {
        assertThrows(RealEstateException.class, () -> propertyService.getPropertiesByPriceRange(-1, 1000));
    }

    @Test
    void getPropertiesByPriceRangeThrowsWhenMinPriceGreaterThanMaxPrice() {
        assertThrows(RealEstateException.class, () -> propertyService.getPropertiesByPriceRange(2000, 1000));
    }

    @Test
    void getPropertiesByPriceRangeReturnsOnlyMatchingProperties() {
        Property inRange = buildProperty(1, 150000);
        Property outOfRange = buildProperty(2, 400000);
        when(propertyRepository.findAll()).thenReturn(List.of(inRange, outOfRange));

        List<Property> result = propertyService.getPropertiesByPriceRange(100000, 250000);

        assertEquals(1, result.size());
        assertEquals(inRange, result.get(0));
    }

    @Test
    void getPropertyByIdThrowsWhenPropertyDoesNotExist() {
        when(propertyRepository.findById(99)).thenReturn(Optional.empty());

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
        Property property = new Property(
                1,
                "Invalid Size",
                LocalDate.now(),
                250000,
                0,
                PropertyType.HOUSE,
                true,
                "img"
        );

        assertThrows(RealEstateException.class, () -> propertyService.saveProperty(property));
        verify(propertyRepository, never()).save(property);
    }

    @Test
    void deletePropertyThrowsWhenPropertyHasBuyers() {
        Property property = buildProperty(1, 300000);
        property.getBuyers().add(new Buyer(
                1,
                "Buyer",
                LocalDate.of(1990, 1, 1),
                1,
                200000,
                BuyerType.INDIVIDUAL,
                true,
                "img"
        ));
        when(propertyRepository.findById(1)).thenReturn(Optional.of(property));

        assertThrows(RealEstateException.class, () -> propertyService.deleteProperty(1));
        verify(propertyRepository, never()).deleteById(1);
    }

    @Test
    void deletePropertyDeletesWhenPropertyExistsAndHasNoBuyers() {
        Property property = buildProperty(1, 300000);
        when(propertyRepository.findById(1)).thenReturn(Optional.of(property));

        propertyService.deleteProperty(1);

        verify(propertyRepository).deleteById(1);
    }

    private static Property buildProperty(int id, double price) {
        return new Property(
                id,
                "Test Property",
                LocalDate.now(),
                price,
                100,
                PropertyType.HOUSE,
                true,
                "img"
        );
    }
}
