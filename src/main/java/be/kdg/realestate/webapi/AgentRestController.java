package be.kdg.realestate.webapi;

import be.kdg.realestate.domain.Agent;
import be.kdg.realestate.service.AgentService;
import be.kdg.realestate.webapi.dto.AgentDto;
import be.kdg.realestate.webapi.dto.CreateAgentDto;
import be.kdg.realestate.webapi.dto.AgentMapper;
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

// REST API used by the standalone client: search agents by name and create a new agent.
@RestController
@RequestMapping("/api/agents")
public class AgentRestController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AgentRestController.class);

    private final AgentService agentService;
    private final AgentMapper agentMapper;

    public AgentRestController(final AgentService agentService, final AgentMapper agentMapper) {
        this.agentService = agentService;
        this.agentMapper = agentMapper;
    }

    @GetMapping
    public ResponseEntity<List<AgentDto>> searchAgents(
            @RequestParam(value = "query", required = false, defaultValue = "") String query) {
        LOGGER.debug("REST: searching agents by name '{}'", query);
        List<Agent> agents = agentService.searchAgentsByName(query);
        return ResponseEntity.ok(agentMapper.toDtoList(agents));
    }

    @PostMapping
    public ResponseEntity<AgentDto> addAgent(@Valid @RequestBody CreateAgentDto dto) {
        LOGGER.debug("REST: adding agent '{}'", dto.name());
        Agent agent = agentMapper.toEntity(dto);
        Agent saved = agentService.addAgent(agent);
        return ResponseEntity.status(HttpStatus.CREATED).body(agentMapper.toDto(saved));
    }
}
