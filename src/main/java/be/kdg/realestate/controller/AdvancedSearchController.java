package be.kdg.realestate.controller;

import be.kdg.realestate.domain.PropertyType;
import be.kdg.realestate.service.PropertyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

// Advanced property searches: luxury, premium, price range and available-by-type.
@Controller
@RequestMapping("/properties/advanced")
public class AdvancedSearchController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdvancedSearchController.class);

    private static final String RESULTS_VIEW = "properties/advanced-search-results";

    private final PropertyService propertyService;

    public AdvancedSearchController(final PropertyService propertyService) {
        this.propertyService = propertyService;
        LOGGER.info("AdvancedSearchController initialized");
    }

    @GetMapping("/search")
    public ModelAndView showAdvancedSearchForm() {
        final ModelAndView mav = new ModelAndView("properties/advanced-search");
        mav.addObject("propertyTypes", PropertyType.values());
        return mav;
    }

    @GetMapping("/luxury")
    public ModelAndView showLuxuryProperties() {
        final ModelAndView mav = new ModelAndView(RESULTS_VIEW);
        mav.addObject("properties", propertyService.getAvailableLuxuryProperties());
        mav.addObject("searchType", "luxury");
        return mav;
    }

    @GetMapping("/premium")
    public ModelAndView showPremiumProperties(@RequestParam(defaultValue = "800000") final Double minPrice) {
        final ModelAndView mav = new ModelAndView(RESULTS_VIEW);
        mav.addObject("properties", propertyService.getPremiumProperties(minPrice));
        mav.addObject("searchType", "premium");
        mav.addObject("minPrice", minPrice);
        return mav;
    }

    @GetMapping("/price-range")
    public ModelAndView searchByPriceRange(
            @RequestParam(required = false, defaultValue = "0") final Double minPrice,
            @RequestParam(required = false, defaultValue = "10000000") final Double maxPrice) {
        final ModelAndView mav = new ModelAndView(RESULTS_VIEW);
        mav.addObject("properties", propertyService.getPropertiesByPriceRange(minPrice, maxPrice));
        mav.addObject("searchType", "priceRange");
        mav.addObject("minPrice", minPrice);
        mav.addObject("maxPrice", maxPrice);
        return mav;
    }

    @GetMapping("/available-by-type")
    public ModelAndView searchAvailableByType(@RequestParam final PropertyType type) {
        final ModelAndView mav = new ModelAndView(RESULTS_VIEW);
        mav.addObject("properties", propertyService.getAvailablePropertiesByType(type));
        mav.addObject("searchType", "availableByType");
        mav.addObject("propertyType", type);
        return mav;
    }
}
