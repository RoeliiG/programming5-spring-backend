package be.kdg.realestate.business.domain.JoinTables;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.websocket.OnError;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@Embeddable
public class PropertyAgentId implements Serializable{

    @Column(name = "property_id")
    private int propertyId;

    @Column(name = "agent_id")
    private int agentId;

    public PropertyAgentId() {}

    public PropertyAgentId(int propertyId, int agentId) {
        this.propertyId = propertyId;
        this.agentId = agentId;
    }

    public int getPropertyId() { return propertyId; }

    public int getAgentId() { return agentId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PropertyAgentId)) return false;
        PropertyAgentId that = (PropertyAgentId) o;
        return propertyId == that.propertyId && agentId == that.agentId;
    }

    @Override
    public int hashCode() { return Objects.hash(propertyId, agentId); }

}
