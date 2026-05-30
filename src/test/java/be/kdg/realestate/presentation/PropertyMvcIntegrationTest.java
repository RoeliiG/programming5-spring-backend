package be.kdg.realestate.presentation;

import be.kdg.realestate.TestHelper;
import be.kdg.realestate.business.domain.AppUser;
import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.PropertyType;
import be.kdg.realestate.business.domain.Enums.Role;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Integration tests for the MVC part of the presentation layer (PropertyController):
 * the listing view (with an optional query parameter) and the detail view (with a path variable
 * and an authorization-aware model attribute).
 */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class PropertyMvcIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TestHelper testHelper;

    private AppUser owner;
    private Property property;

    @BeforeEach
    void setUp() {
        owner = testHelper.user("owner-user", Role.AGENT);
        property = testHelper.property("Downtown House", owner);
    }

    @Test
    void listViewShowsAllProperties() throws Exception {
        mockMvc.perform(get("/properties"))
                .andExpect(status().isOk())
                .andExpect(view().name("properties/properties"))
                .andExpect(model().attributeExists("propertyTypes"))
                .andExpect(model().attribute("properties", hasSize(1)));
    }

    @Test
    void listViewFiltersByTheTypeQueryParameter() throws Exception {
        // The seeded property is a HOUSE.
        mockMvc.perform(get("/properties").param("type", "HOUSE"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedType", PropertyType.HOUSE))
                .andExpect(model().attribute("properties", hasSize(1)));

        mockMvc.perform(get("/properties").param("type", "COMMERCIAL"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("properties", hasSize(0)));
    }

    @Test
    void detailViewExposesCanEditFalseForAnonymousUser() throws Exception {
        mockMvc.perform(get("/properties/{id}", property.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("properties/property-details"))
                .andExpect(model().attribute("property", hasProperty("title", is("Downtown House"))))
                .andExpect(model().attribute("canEdit", is(false)));
    }

    @Test
    @WithUserDetails(value = "owner-user", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void detailViewExposesCanEditTrueForTheOwner() throws Exception {
        mockMvc.perform(get("/properties/{id}", property.getId()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("canEdit", is(true)));
    }

    @AfterEach
    void cleanup() {
        testHelper.cleanup();
    }
}
