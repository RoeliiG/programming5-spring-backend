package be.kdg.realestate.repository.springDataJpa.adapter;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.PropertyType;
import be.kdg.realestate.repository.PropertyJpaRepository;
import be.kdg.realestate.repository.PropertyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Slf4j
@Transactional
public class PropertyRepositoryAdapter implements PropertyRepository {

    private final PropertyJpaRepository propertyJpaRepository;

    @Autowired
    public PropertyRepositoryAdapter(PropertyJpaRepository propertyJpaRepository) {
        this.propertyJpaRepository = propertyJpaRepository;
    }


    @Override
    @Transactional(readOnly = true)
    public List<Property> findAll() {
        return propertyJpaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Property> findByType(PropertyType type) {
        return propertyJpaRepository.findByPropertyType(type);
    }

    @Override
    @Transactional(readOnly = true)
    public Property findById(int id) {
        return propertyJpaRepository.findById(id).orElse(null);
    }

    @Override
    public void save(Property property) {
        propertyJpaRepository.save(property);
    }

    @Override
    public void saveAll(List<Property> properties) {
        propertyJpaRepository.saveAll(properties);
    }

    @Override
    public void deleteById(int id) {
        propertyJpaRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Property> findByAgentId(int agentId) {
        return propertyJpaRepository.findPropertiesByAgentId(agentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Property> findByBuyerId(int buyerId) {
        return propertyJpaRepository.findPropertiesByBuyerId(buyerId);
    }
}
