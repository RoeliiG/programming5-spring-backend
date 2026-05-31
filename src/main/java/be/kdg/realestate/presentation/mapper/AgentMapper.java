package be.kdg.realestate.presentation.mapper;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.presentation.dto.AgentDto;
import be.kdg.realestate.presentation.dto.CreateAgentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.time.LocalDate;
import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AgentMapper {

    @Mapping(target = "agentType", expression = "java(agent.getAgentType().name())")
    AgentDto toDto(Agent agent);

    List<AgentDto> toDtoList(List<Agent> agents);

    // New entity from the client's create request; hireDate is set to today.
    default Agent toEntity(CreateAgentDto dto) {
        return new Agent(0, dto.name(), LocalDate.now(), dto.yearsExperience(),
                dto.rating(), dto.agentType(), dto.active(), dto.photoUrl());
    }
}
