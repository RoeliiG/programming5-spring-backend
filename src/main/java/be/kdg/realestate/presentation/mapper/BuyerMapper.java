package be.kdg.realestate.presentation.mapper;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.presentation.dto.BuyerDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BuyerMapper {

    @Mapping(target = "buyerType", expression = "java(buyer.getBuyerType().name())")
    @Mapping(source = "subscribedToNewsletter", target = "subscribedToNewsletter")
    BuyerDto toDto(Buyer buyer);

    List<BuyerDto> toDtoList(List<Buyer> buyers);
}
