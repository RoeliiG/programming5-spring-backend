package be.kdg.realestate.controller;

import be.kdg.realestate.controller.viewmodel.AgentViewModel;
import be.kdg.realestate.domain.Agent;
import be.kdg.realestate.domain.AgentType;
import be.kdg.realestate.domain.Property;
import be.kdg.realestate.service.AgentService;
import be.kdg.realestate.service.PropertyService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

// Agent listing and filtering, the detail page, and the add-agent form.
@Controller
@RequestMapping("/agents")
public class AgentController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AgentController.class);

    private final AgentService agentService;
    private final PropertyService propertyService;

    public AgentController(final AgentService agentService, final PropertyService propertyService) {
        this.agentService = agentService;
        this.propertyService = propertyService;
        LOGGER.info("AgentController initialized");
    }

    @GetMapping
    public ModelAndView listAgents(@RequestParam(required = false) final String name,
                                   @RequestParam(required = false) final Integer minExperience) {
        final ModelAndView mav = new ModelAndView("agents/agents");
        mav.addObject("agents", agentService.findAgentsByFilters(name, minExperience));
        mav.addObject("searchName", name);
        mav.addObject("searchExperience", minExperience);
        return mav;
    }

    @GetMapping("/add")
    public ModelAndView showAddForm() {
        final ModelAndView mav = new ModelAndView("agents/add-agent");
        mav.addObject("agent", new AgentViewModel());
        mav.addObject("agentTypes", AgentType.values());
        return mav;
    }

    @GetMapping("/{id}")
    public ModelAndView showAgentDetails(@PathVariable final int id) {
        LOGGER.debug("Fetching agent details for ID: {}", id);

        final Agent agent = agentService.getAgentById(id);
        if (agent == null) {
            LOGGER.warn("Agent with ID {} not found", id);
            return new ModelAndView("redirect:/agents");
        }

        final List<Property> properties = propertyService.getPropertiesByAgentId(id);
        final ModelAndView mav = new ModelAndView("agents/agent-details");
        mav.addObject("agent", agent);
        mav.addObject("properties", properties);
        return mav;
    }

    @PostMapping("/add")
    public ModelAndView addAgent(@Valid @ModelAttribute("agent") final AgentViewModel agentViewModel,
                                 final BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            LOGGER.warn("Validation errors on agent form: {}", bindingResult.getAllErrors());
            final ModelAndView mav = new ModelAndView("agents/add-agent");
            mav.addObject("agentTypes", AgentType.values());
            return mav;
        }

        final Agent newAgent = agentViewModel.toDomain();
        agentService.saveAgent(newAgent);
        LOGGER.info("Added agent {} (ID {})", newAgent.getName(), newAgent.getId());

        return new ModelAndView("redirect:/agents");
    }

    @PostMapping("/{id}/delete")
    public String deleteAgent(@PathVariable final int id) {
        agentService.deleteAgent(id);
        return "redirect:/agents";
    }
}
