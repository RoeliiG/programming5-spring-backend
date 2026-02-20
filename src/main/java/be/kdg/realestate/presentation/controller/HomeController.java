package be.kdg.realestate.presentation.controller;

import be.kdg.realestate.business.service.AgentService;
import be.kdg.realestate.business.service.PropertyService;
import be.kdg.realestate.repository.BuyerJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class HomeController {

    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);

    private final PropertyService propertyService;
    private final AgentService agentService;
    private final BuyerJpaRepository buyerRepository;

    @Autowired
    public HomeController(PropertyService propertyService, AgentService agentService, BuyerJpaRepository buyerRepository) {
        this.propertyService = propertyService;
        this.agentService = agentService;
        this.buyerRepository = buyerRepository;
        logger.info("HomeController initialized");
    }

    @GetMapping("/")
    public String home(Model model) {
        logger.debug("Loading home page with statistics");

        int propertyCount = propertyService.getAllProperties().size();
        int agentCount = agentService.getAllAgents().size();
        int buyerCount = buyerRepository.findAll().size();

        logger.debug("Statistics - Properties: {}, Agents: {}, Buyers: {}",
                propertyCount, agentCount, buyerCount);

        model.addAttribute("propertyCount", propertyCount);
        model.addAttribute("agentCount", agentCount);
        model.addAttribute("buyerCount", buyerCount);

        return "home";
    }
}