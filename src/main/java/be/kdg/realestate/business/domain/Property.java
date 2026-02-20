package be.kdg.realestate.business.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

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

    //Many to many relationships with Agents
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "property_agents",
            joinColumns = @JoinColumn(name = "property_id"),
            inverseJoinColumns = @JoinColumn(name = "agent_id"))

    private List<Agent> agents = new ArrayList<>();

    // Manyto Many relationship with Buyer
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "property_buyers",
            joinColumns = @JoinColumn(name = "property_id"),
            inverseJoinColumns = @JoinColumn(name = "buyer_id")
    )
    private List<Buyer> buyers = new ArrayList<>();


    // jpa constructor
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
        this.agents = new ArrayList<>();
        this.buyers = new ArrayList<>();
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

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public List<Agent> getAgents() {
        return agents;
    }

    public List<Buyer> getBuyers() {
        return buyers;
    }


    public boolean isLuxury() {
        return this instanceof LuxuryProperty;
    }


    // Bidirectional
    public void addAgent(Agent agent) {
        if (!this.agents.contains(agent)) {
            this.agents.add(agent);
            agent.addProperty(this);
        }
    }

    public void removeAgent(Agent agent) {
        if (this.agents.contains(agent)) {
            this.agents.remove(agent);
            agent.getProperties().remove(this);
        }
    }

    public void addBuyer(Buyer buyer) {
        if (!this.buyers.contains(buyer)) {
            this.buyers.add(buyer);
            buyer.addProperty(this);
        }
    }

    public void removeBuyer(Buyer buyer) {
        if (this.buyers.contains(buyer)) {
            this.buyers.remove(buyer);
            buyer.getProperties().remove(this);
        }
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
