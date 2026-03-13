package be.kdg.realestate.repository.springDataJpa;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.business.domain.Enums.BuyerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BuyerJpaRepository extends JpaRepository<Buyer, Integer> {

    List<Buyer> findByBuyerType(BuyerType buyerType);

    List<Buyer> findByIsSubscribedToNewsletterTrue();

    @Query("SELECT DISTINCT b FROM Buyer b JOIN b.propertyBuyers pb WHERE pb.id.propertyId = :propertyId")
    List<Buyer> findBuyersByPropertyId(@Param("propertyId") int propertyId);

    @Query("SELECT b FROM Buyer b WHERE b.avgSpending >= :minSpending ORDER BY b.avgSpending DESC")
    List<Buyer> findHighValueBuyers(@Param("minSpending") double minSpending);

    @Query("SELECT b FROM Buyer b LEFT JOIN FETCH b.propertyBuyers pb LEFT JOIN FETCH pb.property WHERE b.id = :id")
    Optional<Buyer> findByIdWithProperties(@Param("id") int id);
}