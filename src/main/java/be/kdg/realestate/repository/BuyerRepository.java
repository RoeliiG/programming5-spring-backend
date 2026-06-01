package be.kdg.realestate.repository;

import be.kdg.realestate.domain.Buyer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Buyer persistence, including the buyers of a property and a JOIN FETCH for the delete check.
@Repository
public interface BuyerRepository extends JpaRepository<Buyer, Integer> {

    @Query("SELECT DISTINCT b FROM Buyer b JOIN b.propertyBuyers pb WHERE pb.id.propertyId = :propertyId")
    List<Buyer> findByPropertyId(@Param("propertyId") int propertyId);

    @Query("SELECT b FROM Buyer b LEFT JOIN FETCH b.propertyBuyers pb LEFT JOIN FETCH pb.property WHERE b.id = :id")
    Optional<Buyer> findByIdWithProperties(@Param("id") int id);
}
