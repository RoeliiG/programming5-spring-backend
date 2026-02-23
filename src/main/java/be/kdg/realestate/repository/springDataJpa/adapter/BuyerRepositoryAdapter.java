package be.kdg.realestate.repository.springDataJpa.adapter;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.repository.BuyerRepository;
import be.kdg.realestate.repository.springDataJpa.BuyerJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapter bridging the generic BuyerRepository interface and Spring Data JPA.
 */
@Repository
@Slf4j
public class BuyerRepositoryAdapter implements BuyerRepository {

    private final BuyerJpaRepository jpaRepository;

    @Autowired
    public BuyerRepositoryAdapter(BuyerJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Buyer> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Buyer findById(int id) {
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public Optional<Buyer> findByIdWithProperties(int id) {
        return jpaRepository.findByIdWithProperties(id);
    }

    @Override
    public void save(Buyer buyer) {
        jpaRepository.save(buyer);
    }

    @Override
    public void saveAll(List<Buyer> buyers) {
        jpaRepository.saveAll(buyers);
    }

    @Override
    public void deleteById(int id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public List<Buyer> findByPropertyId(int propertyId) {
        return jpaRepository.findBuyersByPropertyId(propertyId);
    }
}