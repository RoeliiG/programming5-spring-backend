package be.kdg.realestate.repository;

import be.kdg.realestate.business.domain.Buyer;

import java.util.List;
import java.util.Optional;

public interface BuyerRepository {

    List<Buyer> findAll();

    Buyer findById(int id);

    Optional<Buyer> findByIdWithProperties(int id);

    void save(Buyer buyer);

    void saveAll(List<Buyer> buyers);

    void deleteById(int id);

    List<Buyer> findByPropertyId(int propertyId);
}