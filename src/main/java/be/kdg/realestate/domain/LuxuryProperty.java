package be.kdg.realestate.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;

// A luxury property with extra amenities (pool, spa, gym, concierge, view, parking spots).
@Entity
@DiscriminatorValue("LUXURY")
public class LuxuryProperty extends Property {

    @Column(name = "has_pool")
    private boolean hasPool;

    @Column(name = "has_spa")
    private boolean hasSpa;

    @Column(name = "has_gym")
    private boolean hasGym;

    @Column(name = "concierge_service")
    private boolean conciergeService;

    @Column(name = "view_type", length = 50)
    private String viewType; // Ocean View, Mountain View etc

    @Column(name = "num_parking_spots")
    private int numParkingSpots;

    public LuxuryProperty() {
    }

    public LuxuryProperty(int id, String title, LocalDate listingDate, double price, int sizeSqM, PropertyType propertyType, boolean available, String imageUrl, boolean hasPool, boolean hasSpa, boolean hasGym, boolean conciergeService, String viewType, int numParkingSpots) {
        super(id, title, listingDate, price, sizeSqM, propertyType, available, imageUrl);
        this.hasPool = hasPool;
        this.hasSpa = hasSpa;
        this.hasGym = hasGym;
        this.conciergeService = conciergeService;
        this.viewType = viewType;
        this.numParkingSpots = numParkingSpots;
    }

    public boolean isHasPool() {
        return hasPool;
    }

    public void setHasPool(boolean hasPool) {
        this.hasPool = hasPool;
    }

    public boolean isHasSpa() {
        return hasSpa;
    }

    public void setHasSpa(boolean hasSpa) {
        this.hasSpa = hasSpa;
    }

    public boolean isHasGym() {
        return hasGym;
    }

    public void setHasGym(boolean hasGym) {
        this.hasGym = hasGym;
    }

    public boolean isConciergeService() {
        return conciergeService;
    }

    public void setConciergeService(boolean conciergeService) {
        this.conciergeService = conciergeService;
    }

    public String getViewType() {
        return viewType;
    }

    public void setViewType(String viewType) {
        this.viewType = viewType;
    }

    public Integer getNumParkingSpots() {
        return numParkingSpots;
    }

    public void setNumParkingSpots(Integer numParkingSpots) {
        this.numParkingSpots = numParkingSpots;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" [LUXURY: Pool=%s, Spa=%s, Gym=%s, View=%s]",
                hasPool, hasSpa, hasGym, viewType);
    }
}
