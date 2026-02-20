package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.exception.RealEstateException;
import be.kdg.realestate.exception.ResourceNotFoundException;
import be.kdg.realestate.repository.BuyerJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BuyerServiceImpl implements BuyerService {

    private static final Logger logger = LoggerFactory.getLogger(BuyerServiceImpl.class);

    private final BuyerJpaRepository buyerRepository;

    @Autowired
    public BuyerServiceImpl(BuyerJpaRepository buyerRepository) {
        this.buyerRepository = buyerRepository;
        logger.info("BuyerServiceImpl initialized with repository: {}",
                buyerRepository.getClass().getSimpleName());
    }

    @Override
    public List<Buyer> getAllBuyers() {
        return buyerRepository.findAll();
    }

    @Override
    public Buyer getBuyerById(int id) {
        return buyerRepository.findById(id).orElse(null);
    }

    @Override
    public void saveBuyer(Buyer buyer) {
        buyerRepository.save(buyer);
    }

    @Override
    @Transactional
    public void deleteBuyer(int id) {
        Buyer buyer = buyerRepository.findById(id).orElse(null);
        if (buyer == null) {
            logger.warn("Cannot delete - Buyer with ID {} not found", id);
            throw new ResourceNotFoundException("Buyer", id);
        }

        if (!buyer.getProperties().isEmpty()) {
            logger.warn("Cannot delete buyer {} - has {} associated properties",
                    id, buyer.getProperties().size());
            throw new RealEstateException(
                    String.format("Cannot delete buyer '%s' - they are associated with %d properties. " +
                                    "Please remove property associations first.",
                            buyer.getName(), buyer.getProperties().size()),
                    "BUYER_HAS_PROPERTIES");
        }

        buyerRepository.deleteById(id);
    }
}
