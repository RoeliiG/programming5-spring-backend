package be.kdg.realestate.business.domain;

import be.kdg.realestate.business.domain.Enums.PropertyType;
import be.kdg.realestate.business.domain.JoinTables.PropertyAgent;
import be.kdg.realestate.business.domain.JoinTables.PropertyBuyer;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "properties")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "property_class", discriminatorType = DiscriminatorType.STRING)
@DiscriminatorValue("STANDARD")
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(name = "listing_date", nullable = false)
    private LocalDate listingDate;

    @Column(nullable = false)
    private double price;

    @Column(name = "size_sqm", nullable = false)
    private int sizeSqM;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_type", nullable = false, length = 20)
    private PropertyType propertyType;

    @Column(nullable = false)
    private boolean available;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    /** The AppUser who created/owns this property. Null for admin-seeded records. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    /**
     * Refactored from @ManyToMany
     * Cascade PERSIST+MERGE is used when agents are added to a property via addAgent(), the PropertyAgent join records must be persisted/merged together with the property in the same transaction.
     * orphanRemoval=true ensures join records are deleted when an agent is removed.
     */
    @OneToMany(mappedBy = "property", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
    private List<PropertyAgent> propertyAgents = new ArrayList<>();

    @OneToMany(mappedBy = "property", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
    private List<PropertyBuyer> propertyBuyers = new ArrayList<>();


    public Property() {
    }


    public Property(int id, String title, LocalDate listingDate, double price,
                    int sizeSqM, PropertyType propertyType, boolean available, String imageUrl) {
        this.id = id;
        this.title = title;
        this.listingDate = listingDate;
        this.price = price;
        this.sizeSqM = sizeSqM;
        this.propertyType = propertyType;
        this.available = available;
        this.imageUrl = imageUrl;
    }


    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getListingDate() {
        return listingDate;
    }

    public double getPrice() {
        return price;
    }

    public int getSizeSqM() {
        return sizeSqM;
    }

    public PropertyType getPropertyType() {
        return propertyType;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setListingDate(LocalDate listingDate) {
        this.listingDate = listingDate;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setSizeSqM(int sizeSqM) {
        this.sizeSqM = sizeSqM;
    }

    public void setPropertyType(PropertyType propertyType) {
        this.propertyType = propertyType;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public AppUser getOwner() {
        return owner;
    }

    public void setOwner(AppUser owner) {
        this.owner = owner;
    }

    // Raw accessors to the join enteties
    public List<PropertyAgent> getPropertyAgents() {
        return propertyAgents;
    }

    public List<PropertyBuyer> getPropertyBuyers() {
        return propertyBuyers;
    }

    /**
     * Convenience method: extracts Agents from the join collection.
     * Requires propertyAgents to be loaded (use JOIN FETCH in queries that need this).
     */
    public List<Agent> getAgents() {
        return propertyAgents.stream()
                .map(PropertyAgent::getAgent)
                .collect(Collectors.toList());
    }

    /**
     * Convenience method: extracts Buyers from the join collection.
     * Requires propertyBuyers to be loaded (use JOIN FETCH in queries that need this).
     */
    public List<Buyer> getBuyers() {
        return propertyBuyers.stream()
                .map(PropertyBuyer::getBuyer)
                .collect(Collectors.toList());
    }


    public boolean isLuxury() {
        return this instanceof LuxuryProperty;
    }


    // Bidirectional
    public void addAgent(Agent agent) {
        boolean alreadyLinked = propertyAgents.stream().anyMatch(pa -> pa.getAgent().equals(agent));
        if (!alreadyLinked) {
            PropertyAgent pa = new PropertyAgent(this, agent);
            propertyAgents.add(pa);

            if (!agent.getPropertyAgents().contains(pa)) {
                agent.getPropertyAgents().add(pa);
            }
        }
    }

    public void removeAgent(Agent agent) {
        propertyAgents.removeIf(pa -> {
            if (pa.getAgent().equals(agent)) {
                agent.getPropertyAgents().remove(pa);
                return true;
            }
            return false;
        } );

    }

    public void addBuyer(Buyer buyer) {
        boolean alreadyLinked = propertyBuyers.stream()
                .anyMatch(pb -> pb.getBuyer().equals(buyer));
        if (!alreadyLinked) {
            PropertyBuyer pb = new PropertyBuyer(this, buyer);
            propertyBuyers.add(pb);
            if (!buyer.getPropertyBuyers().contains(pb)) {
                buyer.getPropertyBuyers().add(pb);
            }
        }
    }

    public void removeBuyer(Buyer buyer) {
        propertyBuyers.removeIf(pb -> {
            if (pb.getBuyer().equals(buyer)) {
                buyer.getPropertyBuyers().remove(pb);
                return true;
            }
            return false;
        });
    }


    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MMM-dd");
        return String.format("%s [%.2f euro | %d mS | %s | Listed: %s]",
                title, price, sizeSqM, propertyType, listingDate.format(formatter));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Property)) return false;
        Property property = (Property) o;
        if (id == 0 || property.id == 0) return false;
        return id == property.id;
    }

    @Override
    public int hashCode() {
        return id != 0 ? Integer.hashCode(id) : System.identityHashCode(this);
    }
}
