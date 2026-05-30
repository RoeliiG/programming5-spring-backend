package be.kdg.realestate.presentation.controller;

import be.kdg.realestate.business.service.AgentService;
import be.kdg.realestate.business.service.BuyerService;
import be.kdg.realestate.business.service.PropertyService;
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
    private final BuyerService buyerService;

    @Autowired
    public HomeController(PropertyService propertyService, AgentService agentService, BuyerService buyerService) {
        this.propertyService = propertyService;
        this.agentService = agentService;
        this.buyerService = buyerService;
        logger.info("HomeController initialized");
    }

    @GetMapping("/")
    public String home(Model model) {
        logger.debug("Loading home page with statistics");

        var allProperties = propertyService.getAllProperties();
        var allAgents     = agentService.getAllAgents();
        var allBuyers     = buyerService.getAllBuyers();

        model.addAttribute("propertyCount", allProperties.size());
        model.addAttribute("agentCount",    allAgents.size());
        model.addAttribute("buyerCount",    allBuyers.size());

        // Top 4 agents by rating for the homepage
        var topAgents = allAgents.stream()
                .sorted((a, b) -> Double.compare(b.getRating(), a.getRating()))
                .limit(4)
                .toList();
        model.addAttribute("topAgents", topAgents);

        // First 5 available properties for the carousel
        var featuredProperties = allProperties.stream()
                .filter(p -> p.isAvailable())
                .limit(5)
                .toList();
        model.addAttribute("featuredProperties", featuredProperties);

        return "home";
    }
}