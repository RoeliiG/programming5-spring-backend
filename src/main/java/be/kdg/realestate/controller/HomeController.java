package be.kdg.realestate.controller;

import be.kdg.realestate.service.AgentService;
import be.kdg.realestate.service.BuyerService;
import be.kdg.realestate.service.PropertyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

// Landing page: shows the record counts for properties, agents and buyers.
@Controller
@RequestMapping("/")
public class HomeController {

    private static final Logger LOGGER = LoggerFactory.getLogger(HomeController.class);

    private final PropertyService propertyService;
    private final AgentService agentService;
    private final BuyerService buyerService;

    public HomeController(final PropertyService propertyService, final AgentService agentService,
                          final BuyerService buyerService) {
        this.propertyService = propertyService;
        this.agentService = agentService;
        this.buyerService = buyerService;
        LOGGER.info("HomeController initialized");
    }

    @GetMapping("/")
    public ModelAndView home() {
        final ModelAndView mav = new ModelAndView("home");
        mav.addObject("propertyCount", propertyService.getAllProperties().size());
        mav.addObject("agentCount", agentService.getAllAgents().size());
        mav.addObject("buyerCount", buyerService.getAllBuyers().size());
        return mav;
    }
}