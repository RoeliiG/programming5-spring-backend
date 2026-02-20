package be.kdg.realestate.business.service;

import be.kdg.realestate.business.domain.Buyer;

import java.util.List;

public interface BuyerService {

    List<Buyer> getAllBuyers();

    Buyer getBuyerById(int id);

    void saveBuyer(Buyer buyer);

    void deleteBuyer(int id);
}