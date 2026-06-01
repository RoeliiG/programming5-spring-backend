package be.kdg.realestate.controller;

import be.kdg.realestate.domain.Buyer;
import be.kdg.realestate.domain.Property;
import be.kdg.realestate.service.BuyerService;
import be.kdg.realestate.service.PropertyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

// Buyer listing and detail pages (deleting a buyer is admin-only, enforced in SecurityConfig).
@Controller
@RequestMapping("/buyers")
public class BuyerController {

    private static final Logger LOGGER = LoggerFactory.getLogger(BuyerController.class);

    private final BuyerService buyerService;
    private final PropertyService propertyService;

    public BuyerController(final BuyerService buyerService, final PropertyService propertyService) {
        this.buyerService = buyerService;
        this.propertyService = propertyService;
        LOGGER.info("BuyerController initialized");
    }

    @GetMapping
    public ModelAndView listBuyers() {
        final ModelAndView mav = new ModelAndView("buyers/buyers");
        mav.addObject("buyers", buyerService.getAllBuyers());
        return mav;
    }

    @GetMapping("/{id}")
    public ModelAndView getBuyerDetails(@PathVariable final int id) {
        LOGGER.debug("Fetching buyer details for ID: {}", id);

        final Buyer buyer = buyerService.getBuyerById(id);
        if (buyer == null) {
            LOGGER.warn("Buyer with ID {} not found", id);
            return new ModelAndView("redirect:/buyers");
        }

        final List<Property> properties = propertyService.getPropertiesByBuyerId(id);
        final ModelAndView mav = new ModelAndView("buyers/buyer-details");
        mav.addObject("buyer", buyer);
        mav.addObject("properties", properties);
        return mav;
    }

    @PostMapping("/{id}/delete")
    public String deleteBuyer(@PathVariable final int id) {
        buyerService.deleteBuyer(id);
        return "redirect:/buyers";
    }
}