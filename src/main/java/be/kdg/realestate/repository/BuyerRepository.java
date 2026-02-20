package be.kdg.realestate.repository;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.business.domain.Property;

import java.util.List;

public interface BuyerRepository {

    List<Buyer> findAll();

    Buyer findById(int id);

    void save(Buyer buyer);

    void saveAll(List<Buyer> buyers);

    void deleteById(int id);

    List<Buyer> findByPropertyId(int propertyId);


}
