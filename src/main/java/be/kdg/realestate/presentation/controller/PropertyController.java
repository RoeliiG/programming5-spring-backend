package be.kdg.realestate.presentation.controller;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.business.domain.AppUser;
import be.kdg.realestate.business.domain.Buyer;
import be.kdg.realestate.business.domain.Enums.PropertyType;
import be.kdg.realestate.business.domain.Enums.Role;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.service.AgentService;
import be.kdg.realestate.business.service.BuyerService;
import be.kdg.realestate.business.service.PropertyService;
import be.kdg.realestate.exception.RealEstateException;
import be.kdg.realestate.exception.ResourceNotFoundException;
import be.kdg.realestate.presentation.viewmodels.PropertyViewModel;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    private final BuyerService buyerService;

    @Autowired
    public PropertyController(PropertyService propertyService,
                              AgentService agentService,
                              BuyerService buyerService) {
        this.propertyService = propertyService;
        this.agentService = agentService;
        this.buyerService = buyerService;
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
        return "error/error";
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

        List<Property> properties;
        if (type != null) {
            properties = propertyService.getPropertiesByType(type);
            model.addAttribute("selectedType", type);
        } else {
            properties = propertyService.getAllProperties();
        }

        model.addAttribute("properties", properties);
        model.addAttribute("propertyTypes", PropertyType.values());
        return "properties/properties";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("property", new PropertyViewModel());
        model.addAttribute("propertyTypes", PropertyType.values());
        model.addAttribute("allAgents", agentService.getAllAgents());
        model.addAttribute("allBuyers", buyerService.getAllBuyers());
        return "properties/add-property";
    }

    @PostMapping("/add")
    public String addProperty(@Valid @ModelAttribute("property") PropertyViewModel propertyViewModel,
                              BindingResult bindingResult,
                              Model model,
                              @RequestParam(required = false) List<Integer> agentIds,
                              @RequestParam(required = false) List<Integer> buyerIds,
                              @AuthenticationPrincipal AppUser currentUser,
                              RedirectAttributes redirectAttributes) {
        logger.debug("Handling add property form submit");

        if (bindingResult.hasErrors()) {
            model.addAttribute("propertyTypes", PropertyType.values());
            model.addAttribute("allAgents", agentService.getAllAgents());
            model.addAttribute("allBuyers", buyerService.getAllBuyers());
            return "properties/add-property";
        }

        Property newProperty = propertyViewModel.toDomain();

        // Saves the property, links agents/buyers, and records the creator as owner.
        propertyService.savePropertyWithAssociations(newProperty, agentIds, buyerIds,
                agentService, buyerService, currentUser);

        logger.info("Successfully added property: {}", newProperty.getTitle());
        redirectAttributes.addFlashAttribute("successMessage",
                "Property '" + newProperty.getTitle() + "' added successfully!");
        return "redirect:/properties";
    }

    @GetMapping("/{id}")
    public String showPropertyDetails(@PathVariable int id,
                                      @AuthenticationPrincipal AppUser currentUser,
                                      Model model) {
        logger.debug("Fetching property details for ID: {}", id);

        Property property = propertyService.getPropertyById(id);
        List<Agent> agents = agentService.getAgentsByPropertyId(id);
        List<Buyer> buyers = buyerService.getBuyersByPropertyId(id);

        logger.debug("Property {} has {} agents and {} interested buyers",
                id, agents.size(), buyers.size());

        // Determine if the current user can edit/delete this property
        boolean canEdit = false;
        if (currentUser != null) {
            canEdit = currentUser.getRole() == Role.ADMIN
                    || (property.getOwner() != null
                    && property.getOwner().getId() == currentUser.getId());
        }

        model.addAttribute("property", property);
        model.addAttribute("agents", agents);
        model.addAttribute("buyers", buyers);
        model.addAttribute("canEdit", canEdit);
        return "properties/property-details";
    }

    @PostMapping("/{id}/delete")
    public String deleteProperty(@PathVariable int id,
                                 @AuthenticationPrincipal AppUser currentUser,
                                 RedirectAttributes redirectAttributes) {
        logger.debug("Attempting to delete property with ID: {}", id);
        try {
            propertyService.deleteProperty(id, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Property deleted successfully!");
        } catch (AccessDeniedException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/properties";
    }
}
