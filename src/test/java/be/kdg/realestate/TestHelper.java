package be.kdg.realestate;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.business.domain.AppUser;
import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.AgentType;
import be.kdg.realestate.business.domain.Enums.BuyerType;
import be.kdg.realestate.business.domain.Enums.PropertyType;
import be.kdg.realestate.business.domain.Enums.Role;
import be.kdg.realestate.repository.AgentRepository;
import be.kdg.realestate.repository.AppUserRepository;
import be.kdg.realestate.repository.BuyerRepository;
import be.kdg.realestate.repository.PropertyRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Builds persisted test data and cleans it up again. Shared by the integration tests so each
 * test arranges exactly the rows it needs and nothing leaks between tests.
 */
@Component
public class TestHelper {

    private final PropertyRepository propertyRepository;
    private final AgentRepository agentRepository;
    private final BuyerRepository buyerRepository;
    private final AppUserRepository appUserRepository;

    public TestHelper(PropertyRepository propertyRepository, AgentRepository agentRepository,
                      BuyerRepository buyerRepository, AppUserRepository appUserRepository) {
        this.propertyRepository = propertyRepository;
        this.agentRepository = agentRepository;
        this.buyerRepository = buyerRepository;
        this.appUserRepository = appUserRepository;
    }

    public AppUser user(String username, Role role) {
        return appUserRepository.save(new AppUser(username, "test-password", role));
    }

    public Agent agent(String name) {
        return agentRepository.save(new Agent(0, name, LocalDate.of(2020, 1, 1),
                5, 4.5, AgentType.SALES, true, "photo.png"));
    }

    public Buyer buyer(String name) {
        return buyerRepository.save(new Buyer(0, name, LocalDate.of(1990, 1, 1),
                1, 250000, BuyerType.INDIVIDUAL, true, "pic.png"));
    }

    public Property property(String title, AppUser owner) {
        Property property = new Property(0, title, LocalDate.now(),
                300000, 120, PropertyType.HOUSE, true, "image.png");
        property.setOwner(owner);
        return propertyRepository.save(property);
    }

    public Property propertyWithAgent(String title, AppUser owner, Agent agent) {
        Property property = property(title, owner);
        property.addAgent(agent);
        return propertyRepository.save(property);
    }

    public Property propertyWithBuyer(String title, AppUser owner, Buyer buyer) {
        Property property = property(title, owner);
        property.addBuyer(buyer);
        return propertyRepository.save(property);
    }

    public void cleanup() {
        // Properties first: orphanRemoval deletes the join rows, then the parents can go.
        propertyRepository.deleteAll();
        agentRepository.deleteAll();
        buyerRepository.deleteAll();
        appUserRepository.deleteAll();
    }
}
