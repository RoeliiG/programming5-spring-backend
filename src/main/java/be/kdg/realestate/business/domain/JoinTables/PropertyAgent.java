package be.kdg.realestate.business.domain.JoinTables;


import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.business.domain.Property;
import jakarta.persistence.*;

@Entity
@Table(name = "property_agent")
public class PropertyAgent {

    @EmbeddedId
    private PropertyAgentId id = new PropertyAgentId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("propertyId")
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("agentId")
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;


    public PropertyAgent() {}

    public PropertyAgent(Property property, Agent agent) {
        this.property = property;
        this.agent = agent;
    }

    public PropertyAgentId getId() { return id; }
    public Property getProperty() { return property; }
    public Agent getAgent() { return agent; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PropertyAgent)) return false;
        return id.equals(((PropertyAgent) o).id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }
}

