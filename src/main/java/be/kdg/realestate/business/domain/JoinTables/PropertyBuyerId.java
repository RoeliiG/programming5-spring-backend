package be.kdg.realestate.business.domain.JoinTables;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@Embeddable
public class PropertyBuyerId implements Serializable{

    @Column(name = "property_id")
    private int propertyId;

    @Column(name = "buyer_id")
    private int buyerId;

    public PropertyBuyerId() {}

    public PropertyBuyerId(int propertyId, int buyerId) {
        this.propertyId = propertyId;
        this.buyerId = buyerId;
    }

    public int getPropertyId() { return propertyId; }

    public int getBuyerId() { return buyerId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if(!(o instanceof PropertyBuyerId)) return false;
        PropertyBuyerId that = (PropertyBuyerId) o;
        return propertyId == that.propertyId && buyerId == that.buyerId;
    }

    @Override
    public int hashCode() { return Objects.hash(propertyId, buyerId); }
}