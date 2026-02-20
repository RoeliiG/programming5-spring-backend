package be.kdg.realestate.presentation.controller;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.PropertyType;
import be.kdg.realestate.business.service.AgentService;
import be.kdg.realestate.business.service.PropertyService;
import be.kdg.realestate.exception.RealEstateException;
import be.kdg.realestate.exception.ResourceNotFoundException;
import be.kdg.realestate.presentation.viewmodels.PropertyViewModel;
import be.kdg.realestate.repository.BuyerJpaRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/properties")
public class PropertyController {

    private static final Logger logger = LoggerFactory.getLogger(PropertyController.class);

    private final PropertyService propertyService;
    private final AgentService agentService;
    private final BuyerJpaRepository buyerRepository;

    @Autowired
    public PropertyController(PropertyService propertyService,
                              AgentService agentService,
                              BuyerJpaRepository buyerRepository) {
        this.propertyService = propertyService;
        this.agentService = agentService;
        this.buyerRepository = buyerRepository;
        logger.info("PropertyController initialized");
    }

    @ExceptionHandler(RealEstateException.class)
    public String handleRealEstateException(RealEstateException ex, Model model,
                                            HttpServletRequest request) {
        logger.error("RealEstateException in PropertyController at {}: {} (Code: {})",
                request.getRequestURI(), ex.getMessage(), ex.getErrorCode(), ex);

        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorCode", ex.getErrorCode());
        model.addAttribute("technicalDetails", ex.toString());
        model.addAttribute("requestUrl", request.getRequestURI());
        model.addAttribute("timestamp", java.time.LocalDateTime.now());

        return "error";
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFoundException(ResourceNotFoundException ex, Model model,
                                                  HttpServletRequest request,
                                                  RedirectAttributes redirectAttributes) {
        logger.warn("ResourceNotFoundException in PropertyController: {} with ID {} not found",
                ex.getResourceType(), ex.getResourceId());

        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorType", "warning");

        return "redirect:/properties";
    }

    @GetMapping
    public String showAllProperties(@RequestParam(required = false) PropertyType type,
                                    Model model) {
        logger.debug("Fetching properties for display - type filter: {}", type);

        try {
            List<Property> properties;
            if (type != null) {
                properties = propertyService.getPropertiesByType(type);
                model.addAttribute("selectedType", type);
                logger.debug("Found {} properties of type {}", properties.size(), type);
            } else {
                properties = propertyService.getAllProperties();
                logger.debug("Found {} properties (no filter)", properties.size());
            }

            model.addAttribute("properties", properties);
            model.addAttribute("propertyTypes", PropertyType.values());

            return "properties";
        } catch (Exception ex) {
            logger.error("Error loading properties page: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        logger.debug("Showing add property form");

        try {
            model.addAttribute("property", new PropertyViewModel());
            model.addAttribute("propertyTypes", PropertyType.values());
            model.addAttribute("allAgents", agentService.getAllAgents());
            model.addAttribute("allBuyers", buyerRepository.findAll());

            return "add-property";
        } catch (Exception ex) {
            logger.error("Error loading add property form: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    @PostMapping("/add")
    @Transactional
    public String addProperty(@Valid @ModelAttribute("property") PropertyViewModel propertyViewModel,
                              BindingResult bindingResult,
                              Model model,
                              @RequestParam(required = false) List<Integer> agentIds,
                              @RequestParam(required = false) List<Integer> buyerIds,
                              RedirectAttributes redirectAttributes) {
        logger.debug("Handling add property form submit");

        if (bindingResult.hasErrors()) {
            logger.warn("Validation errors while submitting property form: {}",
                    bindingResult.getAllErrors());

            model.addAttribute("propertyTypes", PropertyType.values());
            model.addAttribute("allAgents", agentService.getAllAgents());
            model.addAttribute("allBuyers", buyerRepository.findAll());
            return "add-property";
        }

        try {
            Property newProperty = propertyViewModel.toDomain();
            propertyService.saveProperty(newProperty);

            int propertyId = newProperty.getId();

            logger.info("Successfully added property: {} (ID: {})",
                    newProperty.getTitle(), newProperty.getId());

            if (agentIds != null && !agentIds.isEmpty()) {
                Property property = propertyService.getPropertyById(propertyId);
                agentIds.forEach(agentId -> {
                    Agent agent = agentService.getAgentById(agentId);
                    property.addAgent(agent);
                });
                propertyService.saveProperty(property);
            }

            if (buyerIds != null && !buyerIds.isEmpty()) {
                Property property = propertyService.getPropertyById(propertyId);
                buyerIds.forEach(buyerId -> {
                    Buyer buyer = buyerRepository.findById(buyerId).orElse(null);
                    if (buyer != null) {
                        property.addBuyer(buyer);
                    }
                });
                propertyService.saveProperty(property);
            }

            redirectAttributes.addFlashAttribute("successMessage",
                    "Property '" + newProperty.getTitle() + "' added successfully!");

            return "redirect:/properties";

        } catch (RealEstateException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error("Unexpected error adding property: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    @GetMapping("/{id}")
    public String showPropertyDetails(@PathVariable int id, Model model) {
        logger.debug("Fetching property details for ID: {}", id);

        try {
            Property property = propertyService.getPropertyById(id);

            List<Agent> agents = agentService.getAgentsByPropertyId(id);
            List<Buyer> buyers = buyerRepository.findBuyersByPropertyId(id);

            logger.debug("Property {} has {} agents and {} interested buyers",
                    id, agents.size(), buyers.size());

            model.addAttribute("property", property);
            model.addAttribute("agents", agents);
            model.addAttribute("buyers", buyers);

            return "property-details";
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error("Error loading property details: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteProperty(@PathVariable int id, RedirectAttributes redirectAttributes) {
        logger.debug("Attempting to delete property with ID: {}", id);

        propertyService.deleteProperty(id);

        redirectAttributes.addFlashAttribute("successMessage",
                "Property deleted successfully!");

        return "redirect:/properties";
    }
}