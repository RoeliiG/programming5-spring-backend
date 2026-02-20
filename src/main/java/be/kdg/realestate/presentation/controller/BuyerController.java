package be.kdg.realestate.presentation.controller;

import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.service.BuyerService;
import be.kdg.realestate.business.service.PropertyService;
import be.kdg.realestate.repository.BuyerJpaRepository;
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

    private final BuyerJpaRepository buyerRepository;
    private final BuyerService buyerService;
    private final PropertyService propertyService;

    @Autowired
    public BuyerController(BuyerJpaRepository buyerRepository, BuyerService buyerService, PropertyService propertyService) {
        this.buyerRepository = buyerRepository;
        this.buyerService = buyerService;
        this.propertyService = propertyService;
    }

    @GetMapping
    public String listBuyers(Model model) {
        List<Buyer> buyers = buyerService.getAllBuyers();
        model.addAttribute("buyers", buyers);
        return "buyers";
    }

    @GetMapping("/{id}")
    public String getBuyerDetails(@PathVariable int id, Model model) {
        Buyer buyer = buyerRepository.findById(id).orElse(null);
        if (buyer == null) {
            return "redirect:/";
        }

        List<Property> properties = propertyService.getPropertiesByBuyerId(id);

        model.addAttribute("buyer", buyer);
        model.addAttribute("properties", properties);
        return "buyer-details";
    }

    @PostMapping("/{id}/delete")
    public String deleteBuyer(@PathVariable int id) {
        buyerService.deleteBuyer(id);
        return "redirect:/buyers";
    }
}