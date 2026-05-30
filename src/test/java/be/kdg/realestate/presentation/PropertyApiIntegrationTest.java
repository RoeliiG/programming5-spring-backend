package be.kdg.realestate.presentation;

import be.kdg.realestate.TestHelper;
import be.kdg.realestate.business.domain.AppUser;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.Role;
import be.kdg.realestate.repository.PropertyRepository;
import com.jayway.jsonpath.JsonPath;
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

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the REST API (PropertyRestController) running through the full Spring
 * context and the Spring Security filter chain, against the test database.
 */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class PropertyApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TestHelper testHelper;
    @Autowired
    private PropertyRepository propertyRepository;

    private AppUser owner;

    @BeforeEach
    void setUp() {
        owner = testHelper.user("owner-user", Role.AGENT);
    }

    // ---- GET /api/properties ----

    @Test
    void getAllReturnsNoContentWhenThereAreNoProperties() throws Exception {
        mockMvc.perform(get("/api/properties"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getAllReturnsThePropertiesWhenPresent() throws Exception {
        testHelper.property("Modern Loft", owner);

        mockMvc.perform(get("/api/properties"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Modern Loft"));
    }

    // ---- GET /api/properties/{id} ----

    @Test
    void getByIdReturnsTheProperty() throws Exception {
        Property property = testHelper.property("Riverside Apartment", owner);

        mockMvc.perform(get("/api/properties/{id}", property.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(property.getId()))
                .andExpect(jsonPath("$.title").value("Riverside Apartment"));
    }

    @Test
    void getByIdReturnsNotFoundForUnknownId() throws Exception {
        mockMvc.perform(get("/api/properties/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    // ---- POST /api/properties ----

    @Test
    @WithUserDetails(value = "owner-user", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void createPropertyAsAuthenticatedUserSetsThemAsOwner() throws Exception {
        String body = """
                {
                  "title": "New Build",
                  "price": 320000,
                  "sizeSqM": 95,
                  "propertyType": "APARTMENT",
                  "available": true,
                  "imageUrl": "img.png"
                }
                """;

        String json = mockMvc.perform(post("/api/properties")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New Build"))
                .andReturn().getResponse().getContentAsString();

        int id = JsonPath.read(json, "$.id");
        Property created = propertyRepository.findByIdWithOwner(id).orElseThrow();
        assertEquals(owner.getId(), created.getOwner().getId());
    }

    @Test
    @WithUserDetails(value = "owner-user", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void createPropertyWithInvalidBodyReturnsBadRequest() throws Exception {
        String invalid = """
                {
                  "title": "",
                  "price": -5,
                  "sizeSqM": 95,
                  "propertyType": "APARTMENT",
                  "available": true
                }
                """;

        mockMvc.perform(post("/api/properties")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createPropertyWhenNotLoggedInReturnsUnauthorized() throws Exception {
        String body = """
                {
                  "title": "New Build",
                  "price": 320000,
                  "sizeSqM": 95,
                  "propertyType": "APARTMENT",
                  "available": true
                }
                """;

        mockMvc.perform(post("/api/properties")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @AfterEach
    void cleanup() {
        testHelper.cleanup();
    }
}
