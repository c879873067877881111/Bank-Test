package com.bank.demo.controller;

import com.bank.demo.config.TestcontainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
public class LikeListControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void getAll_shouldReturnList() throws Exception {
        mockMvc.perform(get("/api/likes"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sn").value(1))
                .andExpect(jsonPath("$[0].productName").value("測試基金"))
                .andExpect(jsonPath("$[0].account").value("11123452"));
    }

    @Transactional
    @Test
    public void add_shouldReturn201() throws Exception {
        String json = """
                {
                    "productName": "新產品",
                    "price": 5000,
                    "feeRate": 0.05,
                    "purchaseQuantity": 3
                }
                """;

        mockMvc.perform(post("/api/likes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sn").exists());
    }

    @Transactional
    @Test
    public void update_shouldReturn200() throws Exception {
        String json = """
                {
                    "productName": "更新產品",
                    "price": 8000,
                    "feeRate": 0.08,
                    "purchaseQuantity": 5
                }
                """;

        mockMvc.perform(put("/api/likes/{sn}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Transactional
    @Test
    public void delete_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/likes/{sn}", 1))
                .andDo(print())
                .andExpect(status().isNoContent());
    }

    @Transactional
    @Test
    public void delete_notFound_shouldReturnError() throws Exception {
        mockMvc.perform(delete("/api/likes/{sn}", 9999))
                .andExpect(status().isInternalServerError());
    }

    @Transactional
    @Test
    public void update_notFound_shouldReturnError() throws Exception {
        String json = """
                {"productName": "基金", "price": 5000, "feeRate": 0.05, "purchaseQuantity": 3}
                """;

        mockMvc.perform(put("/api/likes/{sn}", 9999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isInternalServerError());
    }

    @Test
    public void add_emptyProductName_shouldReturn400() throws Exception {
        String json = """
                {"productName": "", "price": 5000, "feeRate": 0.05, "purchaseQuantity": 3}
                """;

        mockMvc.perform(post("/api/likes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.productName").exists());
    }

    @Test
    public void add_negativePrice_shouldReturn400() throws Exception {
        String json = """
                {"productName": "基金", "price": -1, "feeRate": 0.05, "purchaseQuantity": 3}
                """;

        mockMvc.perform(post("/api/likes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").exists());
    }

    @Test
    public void add_feeRateExceedsOne_shouldReturn400() throws Exception {
        String json = """
                {"productName": "基金", "price": 5000, "feeRate": 2, "purchaseQuantity": 3}
                """;

        mockMvc.perform(post("/api/likes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.feeRate").exists());
    }

    @Test
    public void add_zeroQuantity_shouldReturn400() throws Exception {
        String json = """
                {"productName": "基金", "price": 5000, "feeRate": 0.05, "purchaseQuantity": 0}
                """;

        mockMvc.perform(post("/api/likes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.purchaseQuantity").exists());
    }

    @Test
    public void add_nullFields_shouldReturn400() throws Exception {
        String json = """
                {}
                """;

        mockMvc.perform(post("/api/likes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isNotEmpty());
    }
}