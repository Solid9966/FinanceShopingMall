package com.hanaro.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class AdminUserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "hanaro", roles = "ADMIN")
    void getUsers_supportsKeywordSearch() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .param("keyword", "test"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].email").exists());
    }

    @Test
    @WithMockUser(username = "hanaro", roles = "ADMIN")
    void getUserSubscriptions_supportsStatusFilter() throws Exception {
        mockMvc.perform(get("/api/admin/users/{userId}/subscriptions", 2L)
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    @WithMockUser(username = "hanaro", roles = "ADMIN")
    void processMaturity_beforeMaturity_stillProcessesForAdmin() throws Exception {
        mockMvc.perform(post("/api/admin/users/subscriptions/{subscriptionId}/maturity", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MATURED"))
                .andExpect(jsonPath("$.maturityAccountNumber").exists());
    }
}
