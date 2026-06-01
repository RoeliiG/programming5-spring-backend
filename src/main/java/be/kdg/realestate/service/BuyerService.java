package be.kdg.realestate.service;

import be.kdg.realestate.domain.Buyer;
import be.kdg.realestate.domain.exception.RealEstateException;
import be.kdg.realestate.domain.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.BuyerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Buyer queries and deletion (deletion is blocked while the buyer is linked to properties).
@Service
public class BuyerService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BuyerService.class);

    private final BuyerRepository buyerRepository;

    public BuyerService(final BuyerRepository buyerRepository) {
        this.buyerRepository = buyerRepository;
        LOGGER.info("BuyerService initialized");
    }

    @Transactional(readOnly = true)
    public List<Buyer> getAllBuyers() {
        return buyerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Buyer getBuyerById(int id) {
        return buyerRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Buyer> getBuyersByPropertyId(int propertyId) {
        LOGGER.debug("Fetching buyers for property ID: {}", propertyId);
        return buyerRepository.findByPropertyId(propertyId);
    }

    @Transactional
    public void saveBuyer(Buyer buyer) {
        buyerRepository.save(buyer);
    }

    @Transactional
    public void deleteBuyer(int id) {
        // JOIN FETCH loads buyers with its property links in one query
        Buyer buyer = buyerRepository.findByIdWithProperties(id)
                .orElseThrow(() -> {
                    LOGGER.warn("Cannot delete - Buyer with ID {} not found", id);
                    return new ResourceNotFoundException("Buyer", id);
                });

        if (!buyer.getPropertyBuyers().isEmpty()) {
            LOGGER.warn("Cannot delete buyer {} - has {} associated properties",
                    id, buyer.getPropertyBuyers().size());
            throw new RealEstateException(
                    String.format("Cannot delete buyer '%s' - they are associated with %d properties. " +
                                    "Please remove property associations first.",
                            buyer.getName(), buyer.getPropertyBuyers().size()),
                    "BUYER_HAS_PROPERTIES");
        }

        buyerRepository.deleteById(id);
    }
}