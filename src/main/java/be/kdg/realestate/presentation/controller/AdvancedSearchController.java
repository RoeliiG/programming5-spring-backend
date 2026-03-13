package be.kdg.realestate.presentation.controller;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.PropertyType;
import be.kdg.realestate.business.service.PropertyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/properties/advanced")
public class AdvancedSearchController {

    private static final Logger logger = LoggerFactory.getLogger(AdvancedSearchController.class);

    private final PropertyService propertyService;

    @Autowired
    public AdvancedSearchController(PropertyService propertyService) {
        this.propertyService = propertyService;
        logger.info("AdvancedSearchController initialized");
    }

    @GetMapping("/search")
    public String showAdvancedSearchForm(Model model) {
        model.addAttribute("propertyTypes", PropertyType.values());
        return "properties/advanced-search";
    }

    @GetMapping("/luxury")
    public String showLuxuryProperties(Model model) {
        logger.debug("Fetching luxury properties for display");

        List<Property> luxuryProperties = propertyService.getAvailableLuxuryProperties();
        logger.debug("Found {} luxury properties", luxuryProperties.size());

        model.addAttribute("properties", luxuryProperties);
        model.addAttribute("searchType", "luxury");

        return "properties/advanced-search-results";
    }

    @GetMapping("/premium")
    public String showPremiumProperties(@RequestParam(defaultValue = "800000") Double minPrice,
                                        Model model) {
        logger.debug("Fetching premium properties above price {}", minPrice);

        List<Property> premiumProperties = propertyService.getPremiumProperties(minPrice);
        logger.debug("Found {} premium properties", premiumProperties.size());

        model.addAttribute("properties", premiumProperties);
        model.addAttribute("searchType", "premium");
        model.addAttribute("minPrice", minPrice);

        return "properties/advanced-search-results";
    }

    @GetMapping("/price-range")
    public String searchByPriceRange(@RequestParam(required = false, defaultValue = "0") Double minPrice,
                                     @RequestParam(required = false, defaultValue = "10000000") Double maxPrice,
                                     Model model) {
        logger.debug("Searching properties in price range: {} - {}", minPrice, maxPrice);

        List<Property> properties = propertyService.getPropertiesByPriceRange(minPrice, maxPrice);
        logger.debug("Found {} properties in price range", properties.size());

        model.addAttribute("properties", properties);
        model.addAttribute("searchType", "priceRange");
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "properties/advanced-search-results";
    }

    @GetMapping("/available-by-type")
    public String searchAvailableByType(@RequestParam PropertyType type, Model model) {
        logger.debug("Searching properties available by type: {}", type);

        List<Property> properties = propertyService.getAvailablePropertiesByType(type);
        logger.debug("Found {} properties available by type: {}", properties.size(), type);

        model.addAttribute("properties", properties);
        model.addAttribute("searchType", "availableByType");
        model.addAttribute("propertyType", type);

        return "properties/advanced-search-results";
    }
}