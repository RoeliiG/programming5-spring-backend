package be.kdg.realestate.repository;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.business.domain.BuyerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BuyerJpaRepository extends JpaRepository<Buyer, Integer> {

    List<Buyer> findByBuyerType(BuyerType buyerType);

    List<Buyer> findByIsSubscribedToNewsletterTrue();

    @Query("SELECT b FROM Buyer b JOIN b.properties p WHERE p.id = :propertyId")
    List<Buyer> findBuyersByPropertyId(@Param("propertyId") int propertyId);

    @Query("SELECT b FROM Buyer b WHERE b.avgSpending >= :minSpending ORDER BY b.avgSpending DESC")
    List<Buyer> findHighValueBuyers(@Param("minSpending") double minSpending);
}