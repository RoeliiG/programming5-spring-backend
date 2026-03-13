package be.kdg.realestate.presentation.controller;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.business.domain.Enums.AgentType;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.service.AgentService;
import be.kdg.realestate.business.service.PropertyService;
import be.kdg.realestate.presentation.viewmodels.AgentViewModel;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/agents")
public class AgentController {

    private static final Logger logger = LoggerFactory.getLogger(AgentController.class);

    private final AgentService agentService;
    private final PropertyService propertyService;

    @Autowired
    public AgentController(AgentService agentService, PropertyService propertyService) {
        this.agentService = agentService;
        this.propertyService = propertyService;
        logger.info("AgentController initialized");
    }

    @GetMapping
    public String listAgents(@RequestParam(required = false) String name,
                             @RequestParam(required = false) Integer minExperience,
                             Model model) {
        List<Agent> agents = agentService.findAgentsByFilters(name, minExperience);
        model.addAttribute("agents", agents);
        model.addAttribute("searchName", name);
        model.addAttribute("searchExperience", minExperience);

        return "agents/agents";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("agent", new AgentViewModel());
        model.addAttribute("agentTypes", AgentType.values());
        return "agents/add-agent";
    }

    @GetMapping("/{id}")
    public String showAgentDetails(@PathVariable int id, Model model) {
        logger.debug("Fetching agent details for ID: {}", id);

        Agent agent = agentService.getAgentById(id);

        if (agent == null) {
            logger.warn("Agent with ID {} not found", id);
            return "redirect:/agents";
        }

        List<Property> properties = propertyService.getPropertiesByAgentId(id);
        logger.debug("Agent {} manages {} properties", id, properties.size());

        model.addAttribute("agent", agent);
        model.addAttribute("properties", properties);

        return "agents/agent-details";
    }

    @PostMapping("/add")
    public String addAgent(@Valid @ModelAttribute("agent") AgentViewModel agentViewModel,
                           BindingResult bindingResult,
                           Model model) {
        logger.debug("Handling add agent form submit");

        if (bindingResult.hasErrors()) {
            logger.warn("Validation errors while submitting agent form: {}",
                    bindingResult.getAllErrors());

            model.addAttribute("agentTypes", AgentType.values());
            return "agents/add-agent";
        }

        Agent newAgent = agentViewModel.toDomain();
        agentService.saveAgent(newAgent);

        logger.info("Successfully added agent: {} (ID: {})",
                newAgent.getName(), newAgent.getId());

        return "redirect:/agents";
    }

    @PostMapping("/{id}/delete")
    public String deleteAgent(@PathVariable int id) {
        agentService.deleteAgent(id);
        return "redirect:/agents";
    }
}