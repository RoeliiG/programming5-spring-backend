package be.kdg.realestate.webapi.dto;

import be.kdg.realestate.domain.Buyer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

// Maps Buyer entities to BuyerDto.
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BuyerMapper {

    @Mapping(target = "buyerType", expression = "java(buyer.getBuyerType().name())")
    BuyerDto toDto(Buyer buyer);

    List<BuyerDto> toDtoList(List<Buyer> buyers);
}
