package be.kdg.realestate.presentation;

import be.kdg.realestate.business.domain.AppUser;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.PropertyType;
import be.kdg.realestate.business.domain.Enums.Role;
import be.kdg.realestate.business.service.AgentService;
import be.kdg.realestate.business.service.PropertyService;
import be.kdg.realestate.presentation.controller.PropertyRestController;
import be.kdg.realestate.presentation.dto.PropertyDto;
import be.kdg.realestate.presentation.dto.UpdatePropertyDto;
import be.kdg.realestate.presentation.mapper.AgentMapper;
import be.kdg.realestate.presentation.mapper.PropertyMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Unit test for one REST endpoint (PropertyRestController.updateProperty). The controller is the
 * unit under test; its collaborators are replaced by Mockito mocks via @MockitoBean, so no real
 * service, repository or database logic runs. Covers all three outcomes of the endpoint.
 */
@SpringBootTest
@ActiveProfiles("test")
class PropertyRestControllerUnitTest {

    @Autowired
    private PropertyRestController sut;

    @MockitoBean
    private PropertyService propertyService;
    @MockitoBean
    private PropertyMapper propertyMapper;
    @MockitoBean
    private AgentService agentService;
    @MockitoBean
    private AgentMapper agentMapper;

    private final AppUser currentUser = new AppUser("owner", "pw", Role.AGENT);

    @Test
    void updateReturnsOkAndCallsTheServiceWithTheRightArguments() {
        // Arrange
        UpdatePropertyDto dto = new UpdatePropertyDto("New Title", 400000.0, null, null, null);
        Property updated = new Property(1, "New Title", LocalDate.now(),
                400000.0, 120, PropertyType.HOUSE, true, "img");
        PropertyDto expected = new PropertyDto(1, "New Title", LocalDate.now(),
                400000.0, 120, "HOUSE", true, "img", false);
        given(propertyService.updateProperty(1, "New Title", 400000.0, null, null, null, currentUser))
                .willReturn(updated);
        given(propertyMapper.toDto(updated)).willReturn(expected);

        // Act
        ResponseEntity<?> response = sut.updateProperty(1, dto, currentUser);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
        verify(propertyService).updateProperty(1, "New Title", 400000.0, null, null, null, currentUser);
    }

    @Test
    void updateReturnsForbiddenWhenTheServiceDeniesAccess() {
        // Arrange
        UpdatePropertyDto dto = new UpdatePropertyDto("New Title", 400000.0, null, null, null);
        given(propertyService.updateProperty(1, "New Title", 400000.0, null, null, null, currentUser))
                .willThrow(new AccessDeniedException("not the owner"));

        // Act
        ResponseEntity<?> response = sut.updateProperty(1, dto, currentUser);

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void updateReturnsUnauthorizedAndNeverCallsTheServiceWhenNotLoggedIn() {
        // Arrange
        UpdatePropertyDto dto = new UpdatePropertyDto("New Title", 400000.0, null, null, null);

        // Act
        ResponseEntity<?> response = sut.updateProperty(1, dto, null);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(propertyService, never())
                .updateProperty(anyInt(), any(), any(), any(), any(), any(), any());
    }
}
