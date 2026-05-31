package be.kdg.realestate.presentation.controller;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.business.service.AgentService;
import be.kdg.realestate.presentation.dto.AgentDto;
import be.kdg.realestate.presentation.dto.CreateAgentDto;
import be.kdg.realestate.presentation.mapper.AgentMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/agents")
public class AgentRestController {

    private static final Logger logger = LoggerFactory.getLogger(AgentRestController.class);

    private final AgentService agentService;
    private final AgentMapper agentMapper;

    public AgentRestController(AgentService agentService, AgentMapper agentMapper) {
        this.agentService = agentService;
        this.agentMapper = agentMapper;
    }

    @GetMapping
    public ResponseEntity<List<AgentDto>> searchAgents(
            @RequestParam(value = "query", required = false, defaultValue = "") String query) {
        logger.debug("REST: searching agents by name '{}'", query);
        List<Agent> agents = agentService.searchAgentsByName(query);
        return ResponseEntity.ok(agentMapper.toDtoList(agents));
    }

    @PostMapping
    public ResponseEntity<AgentDto> addAgent(@Valid @RequestBody CreateAgentDto dto) {
        logger.debug("REST: adding agent '{}'", dto.name());
        Agent agent = agentMapper.toEntity(dto);
        Agent saved = agentService.addAgent(agent);
        return ResponseEntity.status(HttpStatus.CREATED).body(agentMapper.toDto(saved));
    }
}
