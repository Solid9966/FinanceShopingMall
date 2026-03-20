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
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "test@example.com", roles = "USER")
    void getProducts_returnsProductList() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").exists());
    }

    @Test
    @WithMockUser(username = "test@example.com", roles = "USER")
    void getProduct_returnsDetail() throws Exception {
        mockMvc.perform(get("/api/products/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").exists());
    }

    @Test
    @WithMockUser(username = "hanaro", roles = "ADMIN")
    void createProduct_withMultipartRequest_returnsCreatedProduct() throws Exception {
        mockMvc.perform(multipart("/api/admin/products")
                        .param("name", "통합테스트 상품")
                        .param("productType", "SAVING")
                        .param("depositAmount", "500000")
                        .param("paymentCycle", "MONTH")
                        .param("period", "12")
                        .param("maturityInterestRate", "3.7")
                        .param("cancelInterestRate", "1.1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("통합테스트 상품"))
                .andExpect(jsonPath("$.productType").value("SAVING"));
    }

    @Test
    @WithMockUser(username = "hanaro", roles = "ADMIN")
    void createProduct_withInvalidRequest_returnsBadRequest() throws Exception {
        mockMvc.perform(multipart("/api/admin/products")
                        .param("name", "")
                        .param("productType", "DEPOSIT")
                        .param("depositAmount", "0")
                        .param("paymentCycle", "MONTH")
                        .param("period", "0")
                        .param("maturityInterestRate", "0")
                        .param("cancelInterestRate", "2.0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @WithMockUser(username = "hanaro", roles = "ADMIN")
    void updateProduct_updatesProductFields() throws Exception {
        mockMvc.perform(multipart("/api/admin/products/{id}", 1L)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        })
                        .param("name", "수정된 상품명")
                        .param("productType", "DEPOSIT")
                        .param("depositAmount", "2000000")
                        .param("period", "6")
                        .param("maturityInterestRate", "3.4")
                        .param("cancelInterestRate", "1.2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("수정된 상품명"))
                .andExpect(jsonPath("$.productType").value("DEPOSIT"));
    }

    @Test
    @WithMockUser(username = "hanaro", roles = "ADMIN")
    void deleteProduct_returnsOk() throws Exception {
        mockMvc.perform(delete("/api/admin/products/{id}", 4L))
                .andExpect(status().isOk());
    }
}
