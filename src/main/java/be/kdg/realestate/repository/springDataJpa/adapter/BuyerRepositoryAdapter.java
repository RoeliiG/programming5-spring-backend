package be.kdg.realestate.repository.springDataJpa.adapter;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.repository.BuyerJpaRepository;
import be.kdg.realestate.repository.BuyerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Slf4j
@Transactional
public class BuyerRepositoryAdapter implements BuyerRepository {

    private final BuyerJpaRepository jpaRepository;

    @Autowired
    public BuyerRepositoryAdapter(BuyerJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Buyer> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Buyer findById(int id) {
        return jpaRepository.findById(id).orElse(null);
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
    @Transactional(readOnly = true)
    public List<Buyer> findByPropertyId(int propertyId) {
        return jpaRepository.findBuyersByPropertyId(propertyId);
    }
}