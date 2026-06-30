package io.github.togogeo.web;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.InputStream;

import io.github.togogeo.TogoGeoService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Teste les endpoints REST auto-exposés, sans contexte Spring complet ni BD. */
class TogoGeoControllerTest {

    private static MockMvc mvc;

    @BeforeAll
    static void setUp() throws Exception {
        TogoGeoService geo;
        try (InputStream in = TogoGeoControllerTest.class.getResourceAsStream("/data/togo-admin.json")) {
            geo = new TogoGeoService(in);
        }
        mvc = MockMvcBuilders.standaloneSetup(new TogoGeoController(geo)).build();
    }

    @Test
    void regionsEndpointReturnsFive() throws Exception {
        mvc.perform(get("/api/togo/regions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].level").value("REGION"))
                .andExpect(jsonPath("$[0].path").exists());
    }

    @Test
    void searchIsAccentInsensitive() throws Exception {
        mvc.perform(get("/api/togo/search").param("q", "agoe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void nearbyReturnsGeolocatedUnits() throws Exception {
        mvc.perform(get("/api/togo/nearby")
                        .param("lat", "6.13").param("lng", "1.22").param("radiusKm", "80"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$[0].latitude").exists());
    }

    @Test
    void cantonsEndpointReturnsAll() throws Exception {
        mvc.perform(get("/api/togo/cantons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(393));
    }
}
