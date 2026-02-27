package be.kdg.realestate.presentation.mapper;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.presentation.dto.AgentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AgentMapper {

    @Mapping(target = "agentType", expression = "java(agent.getAgentType().name())")
    AgentDto toDto(Agent agent);

    List<AgentDto> toDtoList(List<Agent> agents);
}
