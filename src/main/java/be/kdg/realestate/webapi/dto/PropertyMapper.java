package be.kdg.realestate.webapi.dto;

import be.kdg.realestate.domain.Property;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.time.LocalDate;
import java.util.List;

// Maps Property entities to PropertyDto and a CreatePropertyDto to a new Property.
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, imports = LocalDate.class)
public interface PropertyMapper {

    @Mapping(target = "propertyType", expression = "java(property.getPropertyType().name())")
    @Mapping(target = "luxury", expression = "java(property.isLuxury())")
    PropertyDto toDto(Property property);

    List<PropertyDto> toDtoList(List<Property> properties);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "listingDate", expression = "java(LocalDate.now())")
    @Mapping(target = "propertyAgents", ignore = true)
    @Mapping(target = "propertyBuyers", ignore = true)
    @Mapping(target = "agents", ignore = true)
    @Mapping(target = "buyers", ignore = true)
    Property toEntity(CreatePropertyDto dto);
}
