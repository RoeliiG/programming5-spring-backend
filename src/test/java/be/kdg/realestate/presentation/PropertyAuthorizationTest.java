package be.kdg.realestate.presentation;

import be.kdg.realestate.TestHelper;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.Role;
import be.kdg.realestate.repository.PropertyRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Role verification for the requirement: "updating and deleting records is only allowed by the
 * individual user associated with that specific record and the administrator."
 * The authorization is enforced in the service and surfaced through the controllers, which receive
 * the @AuthenticationPrincipal. These tests drive it end-to-end through the security filter chain.
 */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class PropertyAuthorizationTest {

    private static final String PRICE_PATCH = """
            { "price": 400000 }
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TestHelper testHelper;
    @Autowired
    private PropertyRepository propertyRepository;

    private Property property;

    @BeforeEach
    void setUp() {
        var owner = testHelper.user("owner-user", Role.AGENT);
        testHelper.user("admin-user", Role.ADMIN);
        testHelper.user("other-agent", Role.AGENT);
        property = testHelper.property("Owned House", owner);
    }

    // ---- PATCH /api/properties/{id} : update ----

    @Test
    @WithUserDetails(value = "owner-user", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void ownerCanUpdate() throws Exception {
        mockMvc.perform(patch("/api/properties/{id}", property.getId())
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON).content(PRICE_PATCH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(400000.0));
    }

    @Test
    @WithUserDetails(value = "admin-user", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void adminCanUpdateAnyProperty() throws Exception {
        mockMvc.perform(patch("/api/properties/{id}", property.getId())
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON).content(PRICE_PATCH))
                .andExpect(status().isOk());
    }

    @Test
    @WithUserDetails(value = "other-agent", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void anotherAgentCannotUpdate() throws Exception {
        mockMvc.perform(patch("/api/properties/{id}", property.getId())
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON).content(PRICE_PATCH))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCannotUpdate() throws Exception {
        mockMvc.perform(patch("/api/properties/{id}", property.getId())
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON).content(PRICE_PATCH))
                .andExpect(status().isUnauthorized());
    }

    // ---- DELETE /api/properties/{id} : delete via REST ----

    @Test
    @WithUserDetails(value = "owner-user", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void ownerCanDelete() throws Exception {
        mockMvc.perform(delete("/api/properties/{id}", property.getId()).with(csrf()))
                .andExpect(status().isNoContent());
        assertTrue(propertyRepository.findById(property.getId()).isEmpty());
    }

    @Test
    @WithUserDetails(value = "admin-user", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void adminCanDeleteAnyProperty() throws Exception {
        mockMvc.perform(delete("/api/properties/{id}", property.getId()).with(csrf()))
                .andExpect(status().isNoContent());
        assertTrue(propertyRepository.findById(property.getId()).isEmpty());
    }

    @Test
    @WithUserDetails(value = "other-agent", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void anotherAgentCannotDelete() throws Exception {
        mockMvc.perform(delete("/api/properties/{id}", property.getId()).with(csrf()))
                .andExpect(status().isForbidden());
        assertTrue(propertyRepository.findById(property.getId()).isPresent());
    }

    @Test
    void anonymousCannotDelete() throws Exception {
        mockMvc.perform(delete("/api/properties/{id}", property.getId()).with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    // ---- POST /properties/{id}/delete : delete via the MVC form ----

    @Test
    @WithUserDetails(value = "other-agent", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void mvcDeleteByAnotherAgentKeepsTheProperty() throws Exception {
        mockMvc.perform(post("/properties/{id}/delete", property.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertTrue(propertyRepository.findById(property.getId()).isPresent());
    }

    @Test
    @WithUserDetails(value = "owner-user", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void mvcDeleteByOwnerRemovesTheProperty() throws Exception {
        mockMvc.perform(post("/properties/{id}/delete", property.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertTrue(propertyRepository.findById(property.getId()).isEmpty());
    }

    @AfterEach
    void cleanup() {
        testHelper.cleanup();
    }
}
