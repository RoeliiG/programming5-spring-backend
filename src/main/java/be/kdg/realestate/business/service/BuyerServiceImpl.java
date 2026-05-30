package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.exception.RealEstateException;
import be.kdg.realestate.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.BuyerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BuyerServiceImpl implements BuyerService {

    private static final Logger logger = LoggerFactory.getLogger(BuyerServiceImpl.class);

    private final BuyerRepository buyerRepository;

    @Autowired
    public BuyerServiceImpl(BuyerRepository buyerRepository) {
        this.buyerRepository = buyerRepository;
        logger.info("BuyerServiceImpl initialized");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Buyer> getAllBuyers() {
        return buyerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Buyer getBuyerById(int id) {
        return buyerRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Buyer> getBuyersByPropertyId(int propertyId) {
        logger.debug("Fetching buyers for property ID: {}", propertyId);
        return buyerRepository.findByPropertyId(propertyId);
    }

    @Override
    @Transactional
    public void saveBuyer(Buyer buyer) {
        buyerRepository.save(buyer);
    }

    @Override
    @Transactional
    public void deleteBuyer(int id) {
        // JOIN FETCH loads buyers with its property links in one query
        Buyer buyer = buyerRepository.findByIdWithProperties(id)
                .orElseThrow(() -> {
                    logger.warn("Cannot delete - Buyer with ID {} not found", id);
                    return new ResourceNotFoundException("Buyer", id);
                });

        if (!buyer.getPropertyBuyers().isEmpty()) {
            logger.warn("Cannot delete buyer {} - has {} associated properties",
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