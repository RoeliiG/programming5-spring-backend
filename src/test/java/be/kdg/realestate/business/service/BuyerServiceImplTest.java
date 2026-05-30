package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.business.domain.Enums.BuyerType;
import be.kdg.realestate.repository.BuyerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuyerServiceImplTest {

    @Mock
    private BuyerRepository buyerRepository;

    private BuyerServiceImpl buyerService;

    @BeforeEach
    void setUp() {
        buyerService = new BuyerServiceImpl(buyerRepository);
    }

    @Test
    void getBuyerByIdReturnsBuyerWhenFound() {
        Buyer buyer = buildBuyer(1, "Alice");
        when(buyerRepository.findById(1)).thenReturn(Optional.of(buyer));

        Buyer result = buyerService.getBuyerById(1);

        assertEquals(buyer, result);
    }

    @Test
    void getBuyerByIdReturnsNullWhenNotFound() {
        when(buyerRepository.findById(99)).thenReturn(Optional.empty());

        Buyer result = buyerService.getBuyerById(99);

        assertNull(result);
    }

    @Test
    void saveBuyerDelegatesToRepository() {
        Buyer buyer = buildBuyer(2, "Bob");

        buyerService.saveBuyer(buyer);

        verify(buyerRepository).save(buyer);
    }

    @Test
    void deleteBuyerThrowsWhenBuyerNotFound() {
        when(buyerRepository.findByIdWithProperties(10)).thenReturn(Optional.empty());

        assertThrows(be.kdg.realestate.exception.ResourceNotFoundException.class,
                () -> buyerService.deleteBuyer(10));
        verify(buyerRepository, never()).deleteById(10);
    }

    @Test
    void deleteBuyerDeletesWhenBuyerExistsAndHasNoProperties() {
        Buyer buyer = buildBuyer(10, "Alice");
        when(buyerRepository.findByIdWithProperties(10)).thenReturn(Optional.of(buyer));

        buyerService.deleteBuyer(10);

        verify(buyerRepository).deleteById(10);
    }

    private static Buyer buildBuyer(int id, String name) {
        return new Buyer(id, name, LocalDate.of(1992, 5, 10),
                2, 250000, BuyerType.INDIVIDUAL, true, "img");
    }
}