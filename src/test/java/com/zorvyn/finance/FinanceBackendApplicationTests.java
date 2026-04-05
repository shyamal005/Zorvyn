package com.zorvyn.finance;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class FinanceBackendApplicationTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void viewerGets403OnLedger() throws Exception {
        var token = tokenFor("viewer", "viewer123");
        mockMvc.perform(get("/api/records").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void viewerStillSeesDashboard() throws Exception {
        var token = tokenFor("viewer", "viewer123");
        mockMvc.perform(get("/api/dashboard/summary").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void analystCanHitRecords() throws Exception {
        var token = tokenFor("analyst", "analyst123");
        mockMvc.perform(get("/api/records").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void summaryRejectsFromAfterTo() throws Exception {
        var token = tokenFor("viewer", "viewer123");
        mockMvc.perform(get("/api/dashboard/summary")
                        .param("from", "2030-01-01")
                        .param("to", "2020-01-01")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void healthIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    private String tokenFor(String user, String pass) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                "{\"username\":\"" + user + "\",\"password\":\"" + pass + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("accessToken").asText();
    }
}
