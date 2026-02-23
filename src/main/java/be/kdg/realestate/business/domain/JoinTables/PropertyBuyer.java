package be.kdg.realestate.business.domain.JoinTables;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.business.domain.Property;
import jakarta.persistence.*;

@Entity
@Table(name = "property_buyer")
public class PropertyBuyer {

    @EmbeddedId
    private PropertyBuyerId id = new PropertyBuyerId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("propertyId")
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("buyerId")
    @JoinColumn(name = "buyer_id", nullable = false)
    private Buyer buyer;

    public PropertyBuyer() {}

    public PropertyBuyer(Property property, Buyer buyer) {
        this.property = property;
        this.buyer = buyer;
        this.id = new PropertyBuyerId(property.getId(), buyer.getId());
    }

    public PropertyBuyerId getId() { return id; }
    public Property getProperty() { return property; }
    public Buyer getBuyer() { return buyer; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PropertyBuyer)) return false;
        return id.equals(((PropertyBuyer) o).id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }
}