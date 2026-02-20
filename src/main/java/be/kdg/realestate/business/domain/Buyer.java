package be.kdg.realestate.business.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "buyers")
public class Buyer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "total_purchases", nullable = false)
    private int totalPurchases;

    @Column(name = "avg_spending", nullable = false)
    private double avgSpending;

    @Enumerated(EnumType.STRING)
    @Column(name = "buyer_type", nullable = false, length = 50)
    private BuyerType buyerType;

    @Column(name = "is_subscribed_to_newsletter", nullable = false)
    private boolean isSubscribedToNewsletter;

    @Column(name = "profile_pic_url", length = 500)
    private String profilePicUrl;

    // Many to Many relationship with Property (inverse side)
    @ManyToMany(mappedBy = "buyers", fetch = FetchType.LAZY)
    private List<Property> properties = new ArrayList<>();

    public Buyer() {
    }

    public Buyer(int id, String name, LocalDate birthDate, int totalPurchases,
                 double avgSpending, BuyerType buyerType, boolean isSubscribedToNewsletter, String profilePicUrl) {
        this.id = id;
        this.name = name;
        this.birthDate = birthDate;
        this.totalPurchases = totalPurchases;
        this.avgSpending = avgSpending;
        this.buyerType = buyerType;
        this.isSubscribedToNewsletter = isSubscribedToNewsletter;
        this.profilePicUrl = profilePicUrl;
        this.properties = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public int getTotalPurchases() {
        return totalPurchases;
    }

    public double getAvgSpending() {
        return avgSpending;
    }

    public BuyerType getBuyerType() {
        return buyerType;
    }

    public boolean isSubscribedToNewsletter() {
        return isSubscribedToNewsletter;
    }

    public String getProfilePicUrl() {
        return profilePicUrl;
    }

    public List<Property> getProperties() {
        return properties;
    }

    public void addProperty(Property property) {
        if (!this.properties.contains(property)) {
            this.properties.add(property);
        }
    }

    public void removeProperty(Property property) {
        if (this.properties.contains(property)) {
            this.properties.remove(property);
        }
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MMM-dd");
        return String.format("%s (born %s | %d purchases | Avg: %.2f euro | %s)",
                name, birthDate.format(formatter), totalPurchases, avgSpending, buyerType);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Buyer)) return false;
        Buyer buyer = (Buyer) o;
        if (id == 0 || buyer.id == 0) return false;
        return id == buyer.id;
    }

    @Override
    public int hashCode() {
        return id != 0 ? Integer.hashCode(id) : System.identityHashCode(this);
    }
}
