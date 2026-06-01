package be.kdg.realestate.controller;

import be.kdg.realestate.controller.viewmodel.PropertyViewModel;
import be.kdg.realestate.domain.Agent;
import be.kdg.realestate.domain.AppUser;
import be.kdg.realestate.domain.Buyer;
import be.kdg.realestate.domain.Property;
import be.kdg.realestate.domain.PropertyType;
import be.kdg.realestate.domain.Role;
import be.kdg.realestate.domain.exception.ResourceNotFoundException;
import be.kdg.realestate.service.AgentService;
import be.kdg.realestate.service.BuyerService;
import be.kdg.realestate.service.PropertyService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// Property listing, detail, add form and delete. RealEstateException is handled globally;
// a missing property redirects back to the list with a flash message.
@Controller
@RequestMapping("/properties")
public class PropertyController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PropertyController.class);

    private final PropertyService propertyService;
    private final AgentService agentService;
    private final BuyerService buyerService;

    public PropertyController(final PropertyService propertyService,
                              final AgentService agentService,
                              final BuyerService buyerService) {
        this.propertyService = propertyService;
        this.agentService = agentService;
        this.buyerService = buyerService;
        LOGGER.info("PropertyController initialized");
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(final ResourceNotFoundException ex,
                                         final RedirectAttributes redirectAttributes) {
        LOGGER.warn("{} with id {} not found", ex.getResourceType(), ex.getResourceId());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorType", "warning");
        return "redirect:/properties";
    }

    @GetMapping
    public ModelAndView showAllProperties(@RequestParam(required = false) final PropertyType type) {
        final ModelAndView mav = new ModelAndView("properties/properties");
        if (type != null) {
            mav.addObject("properties", propertyService.getPropertiesByType(type));
            mav.addObject("selectedType", type);
        } else {
            mav.addObject("properties", propertyService.getAllProperties());
        }
        mav.addObject("propertyTypes", PropertyType.values());
        return mav;
    }

    @GetMapping("/add")
    public ModelAndView showAddForm() {
        final ModelAndView mav = new ModelAndView("properties/add-property");
        mav.addObject("property", new PropertyViewModel());
        addFormReferenceData(mav);
        return mav;
    }

    @PostMapping("/add")
    public ModelAndView addProperty(@Valid @ModelAttribute("property") final PropertyViewModel propertyViewModel,
                                    final BindingResult bindingResult,
                                    @RequestParam(required = false) final List<Integer> agentIds,
                                    @RequestParam(required = false) final List<Integer> buyerIds,
                                    @AuthenticationPrincipal final AppUser currentUser,
                                    final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            final ModelAndView mav = new ModelAndView("properties/add-property");
            addFormReferenceData(mav);
            return mav;
        }

        final Property newProperty = propertyViewModel.toDomain();
        // saves the property, links the chosen agents/buyers and records the creator as owner
        propertyService.savePropertyWithAssociations(newProperty, agentIds, buyerIds, currentUser);

        LOGGER.info("Added property {}", newProperty.getTitle());
        redirectAttributes.addFlashAttribute("successMessage",
                "Property '" + newProperty.getTitle() + "' added successfully!");
        return new ModelAndView("redirect:/properties");
    }

    @GetMapping("/{id}")
    public ModelAndView showPropertyDetails(@PathVariable final int id,
                                            @AuthenticationPrincipal final AppUser currentUser) {
        final Property property = propertyService.getPropertyById(id);
        final List<Agent> agents = agentService.getAgentsByPropertyId(id);
        final List<Buyer> buyers = buyerService.getBuyersByPropertyId(id);

        final ModelAndView mav = new ModelAndView("properties/property-details");
        mav.addObject("property", property);
        mav.addObject("agents", agents);
        mav.addObject("buyers", buyers);
        mav.addObject("canEdit", mayEdit(property, currentUser));
        return mav;
    }

    @PostMapping("/{id}/delete")
    public String deleteProperty(@PathVariable final int id,
                                 @AuthenticationPrincipal final AppUser currentUser,
                                 final RedirectAttributes redirectAttributes) {
        try {
            propertyService.deleteProperty(id, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Property deleted successfully!");
        } catch (final AccessDeniedException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/properties";
    }

    private void addFormReferenceData(final ModelAndView mav) {
        mav.addObject("propertyTypes", PropertyType.values());
        mav.addObject("allAgents", agentService.getAllAgents());
        mav.addObject("allBuyers", buyerService.getAllBuyers());
    }

    private boolean mayEdit(final Property property, final AppUser user) {
        if (user == null) {
            return false;
        }
        return user.getRole() == Role.ADMIN
                || (property.getOwner() != null && property.getOwner().getId() == user.getId());
    }
}
