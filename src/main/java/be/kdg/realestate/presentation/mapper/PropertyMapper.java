package be.kdg.realestate.presentation.mapper;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.presentation.dto.PropertyDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PropertyMapper {

    @Mapping(target = "propertyType", expression = "java(property.getPropertyType().name())")
    @Mapping(target = "luxury", expression = "java(property.isLuxury())")
    PropertyDto toDto(Property property);

    List<PropertyDto> toDtoList(List<Property> properties);
}
