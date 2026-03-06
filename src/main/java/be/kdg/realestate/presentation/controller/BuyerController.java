package be.kdg.realestate.presentation.controller;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.service.BuyerService;
import be.kdg.realestate.business.service.PropertyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/buyers")
public class BuyerController {

    private static final Logger logger = LoggerFactory.getLogger(BuyerController.class);

    private final BuyerService buyerService;
    private final PropertyService propertyService;

    @Autowired
    public BuyerController(BuyerService buyerService, PropertyService propertyService) {
        this.buyerService = buyerService;
        this.propertyService = propertyService;
        logger.info("BuyerController initialized");
    }

    @GetMapping
    public String listBuyers(Model model) {
        List<Buyer> buyers = buyerService.getAllBuyers();
        model.addAttribute("buyers", buyers);
        return "buyers/buyers";
    }

    @GetMapping("/{id}")
    public String getBuyerDetails(@PathVariable int id, Model model) {
        logger.debug("Fetching buyer details for ID: {}", id);

        Buyer buyer = buyerService.getBuyerById(id);
        if (buyer == null) {
            logger.warn("Buyer with ID {} not found", id);
            return "redirect:/buyers";
        }

        List<Property> properties = propertyService.getPropertiesByBuyerId(id);
        logger.debug("Buyer {} has {} associated properties", id, properties.size());

        model.addAttribute("buyer", buyer);
        model.addAttribute("properties", properties);
        return "buyers/buyer-details";
    }

    @PostMapping("/{id}/delete")
    public String deleteBuyer(@PathVariable int id) {
        buyerService.deleteBuyer(id);
        return "redirect:/buyers";
    }
}