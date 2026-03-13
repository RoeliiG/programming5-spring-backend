package be.kdg.realestate.business.domain;

import be.kdg.realestate.business.domain.Enums.AgentType;
import be.kdg.realestate.business.domain.JoinTables.PropertyAgent;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "agents")
public class Agent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(name = "years_experience", nullable = false)
    private int yearsExperience;

    @Column(nullable = false)
    private double rating;

    @Enumerated(EnumType.STRING)
    @Column(name = "agent_type", nullable = false, length = 20)
    private AgentType agentType;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    // property-agents links are managed from the Property side
    @OneToMany(mappedBy = "agent", fetch = FetchType.LAZY)
    private List<PropertyAgent> propertyAgents = new ArrayList<>();

    public Agent() {
    }

    public Agent(int id, String name, LocalDate hireDate, int yearsExperience,
                 double rating, AgentType agentType, boolean active, String photoUrl) {
        this.id = id;
        this.name = name;
        this.hireDate = hireDate;
        this.yearsExperience = yearsExperience;
        this.rating = rating;
        this.agentType = agentType;
        this.active = active;
        this.photoUrl = photoUrl;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public int getYearsExperience() {
        return yearsExperience;
    }

    public double getRating() {
        return rating;
    }

    public AgentType getAgentType() {
        return agentType;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public List<PropertyAgent> getPropertyAgents() { return propertyAgents; }

    public List<Property> getProperties() {
        return propertyAgents.stream()
                .map(PropertyAgent::getProperty)
                .collect(Collectors.toList());
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MMM-dd");
        return String.format("%s (hired %s | %d yrs exp | Rating: %.1f | %s)",
                name, hireDate.format(formatter), yearsExperience, rating, agentType);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Agent)) return false;
        Agent agent = (Agent) o;
        if (id == 0 || agent.id == 0) return false;
        return id == agent.id;
    }

    @Override
    public int hashCode() {
        return id != 0 ? Integer.hashCode(id) : System.identityHashCode(this);
    }
}

