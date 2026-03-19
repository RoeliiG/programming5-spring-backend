package be.kdg.realestate.presentation.controller;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.business.domain.AppUser;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.service.AgentService;
import be.kdg.realestate.business.service.PropertyService;
import be.kdg.realestate.presentation.dto.AgentDto;
import be.kdg.realestate.presentation.dto.CreatePropertyDto;
import be.kdg.realestate.presentation.dto.ErrorDto;
import be.kdg.realestate.presentation.dto.PropertyDto;
import be.kdg.realestate.presentation.dto.UpdatePropertyDto;
import be.kdg.realestate.presentation.mapper.AgentMapper;
import be.kdg.realestate.presentation.mapper.PropertyMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/properties")
public class PropertyRestController {

    private static final Logger logger = LoggerFactory.getLogger(PropertyRestController.class);

    private final PropertyService propertyService;
    private final AgentService agentService;
    private final PropertyMapper propertyMapper;
    private final AgentMapper agentMapper;

    public PropertyRestController(PropertyService propertyService,
                                  AgentService agentService,
                                  PropertyMapper propertyMapper,
                                  AgentMapper agentMapper) {
        this.propertyService = propertyService;
        this.agentService = agentService;
        this.propertyMapper = propertyMapper;
        this.agentMapper = agentMapper;
    }

    @GetMapping
    public ResponseEntity<List<PropertyDto>> getAllProperties() {
        logger.debug("REST: fetching all properties");
        List<Property> properties = propertyService.getAllProperties();
        if (properties.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(propertyMapper.toDtoList(properties));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyDto> getPropertyById(@PathVariable int id) {
        logger.debug("REST: fetching property with ID {}", id);
        Property property = propertyService.getPropertyById(id);
        return ResponseEntity.ok(propertyMapper.toDto(property));
    }

    @GetMapping("/{id}/agents")
    public ResponseEntity<List<AgentDto>> getAgentsByPropertyId(@PathVariable int id) {
        logger.debug("REST: fetching agents for property with ID {}", id);

        propertyService.getPropertyById(id);
        List<Agent> agents = agentService.getAgentsByPropertyId(id);
        if (agents.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(agentMapper.toDtoList(agents));
    }

    /**
     * Create a new property. Requires authentication (AGENT or ADMIN).
     * The current user becomes the owner of the created property.
     */
    @PostMapping
    public ResponseEntity<?> createProperty(@Valid @RequestBody CreatePropertyDto createDto,
                                            @AuthenticationPrincipal AppUser currentUser) {
        logger.debug("REST: creating property with title '{}'", createDto.title());

        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorDto(401, "Authentication required to create a property.", "UNAUTHORIZED"));
        }

        Property property = propertyMapper.toEntity(createDto);
        property.setOwner(currentUser);
        propertyService.saveProperty(property);
        return ResponseEntity.status(HttpStatus.CREATED).body(propertyMapper.toDto(property));
    }

    /**
     * Partially update a property. Requires the requesting user to be the owner or ADMIN.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<?> updateProperty(@PathVariable int id,
                                            @Valid @RequestBody UpdatePropertyDto updateDto,
                                            @AuthenticationPrincipal AppUser currentUser) {
        logger.debug("REST: updating property with ID {}", id);

        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorDto(401, "Authentication required.", "UNAUTHORIZED"));
        }

        try {
            Property updated = propertyService.updateProperty(
                    id,
                    updateDto.title(),
                    updateDto.price(),
                    updateDto.sizeSqM(),
                    updateDto.available(),
                    updateDto.imageUrl(),
                    currentUser
            );
            return ResponseEntity.ok(propertyMapper.toDto(updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorDto(403, e.getMessage(), "FORBIDDEN"));
        }
    }

    /**
     * Delete a property. Requires the requesting user to be the owner or ADMIN.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProperty(@PathVariable int id,
                                            @AuthenticationPrincipal AppUser currentUser) {
        logger.debug("REST: deleting property with ID {}", id);

        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorDto(401, "Authentication required.", "UNAUTHORIZED"));
        }

        try {
            propertyService.deleteProperty(id, currentUser);
            return ResponseEntity.noContent().build();
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorDto(403, e.getMessage(), "FORBIDDEN"));
        }
    }
}
