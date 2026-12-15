package com.sms.main.finance.controller;

import com.sms.main.finance.entity.Asset;
import com.sms.main.finance.service.AssetService;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
@WebMvcTest(AssetController.class)
@AutoConfigureMockMvc(addFilters = false)
class AssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AssetService service;

    @Autowired
    private ObjectMapper objectMapper;

    private Asset sampleAsset() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setAssetName("Dell Desktop Computer");
        asset.setAssetType("Computer");
        asset.setCategory("PHYSICAL");
        asset.setAssetTag("SCA-IT-001");
        asset.setResponsiblePerson("Cruz, Maria");
        asset.setLocation("Computer Lab 1");
        asset.setStatus("IN_USE");
        asset.setPurchaseCost(new BigDecimal("25000.00"));
        asset.setCurrentValue(new BigDecimal("18000.00"));
        asset.setDepreciation(new BigDecimal("7000.00"));
        asset.setPurchaseDate(LocalDate.of(2024, 6, 1));
        asset.setWarrantyExpiry(LocalDate.of(2027, 6, 1));
        asset.setExpectedLifespan("5 years");
        asset.setVendorName("Tech Supplies Inc.");
        asset.setVendorContact("09171234567");
        return asset;
    }

    @Test
    void testGetAllAssetsReturnsPage() throws Exception {
        Page<Asset> page = new PageImpl<>(List.of(sampleAsset()), PageRequest.of(0, 20), 1);
        when(service.getAllAssets(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/assets").sessionAttr("role", "ADMIN"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.content[0].assetTag").value("SCA-IT-001"))
            .andExpect(jsonPath("$.content[0].status").value("IN_USE"));
    }

    @Test
    void testGetAllAssetsAllowsAccountantAndFinance() throws Exception {
        Page<Asset> page = new PageImpl<>(List.of(sampleAsset()), PageRequest.of(0, 20), 1);
        when(service.getAllAssets(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/assets").sessionAttr("role", "ACCOUNTANT"))
            .andExpect(status().isOk());
        mockMvc.perform(get("/api/assets").sessionAttr("role", "FINANCE"))
            .andExpect(status().isOk());
    }

    @Test
    void testGetAllAssetsRejectsUnauthorizedRole() throws Exception {
        mockMvc.perform(get("/api/assets").sessionAttr("role", "TEACHER"))
            .andExpect(status().isForbidden());
    }

    @Test
    void testGetAllAssetsRejectsMissingRole() throws Exception {
        mockMvc.perform(get("/api/assets"))
            .andExpect(status().isForbidden());
    }

    @Test
    void testGetAssetById() throws Exception {
        when(service.getAssetById(1L)).thenReturn(sampleAsset());

        mockMvc.perform(get("/api/assets/1").sessionAttr("role", "ADMIN"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testGetAssetByIdNotFound() throws Exception {
        when(service.getAssetById(99L))
            .thenThrow(new RuntimeException("Asset record not found"));

        mockMvc.perform(get("/api/assets/99").sessionAttr("role", "ADMIN"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testCreateAsset() throws Exception {
        Asset created = sampleAsset();
        when(service.createAsset(any(Asset.class))).thenReturn(created);

        mockMvc.perform(post("/api/assets")
                .sessionAttr("role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(created)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.assetTag").value("SCA-IT-001"));
    }

    @Test
    void testCreateAssetRejectsUnauthorizedRole() throws Exception {
        mockMvc.perform(post("/api/assets")
                .sessionAttr("role", "TEACHER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleAsset())))
            .andExpect(status().isForbidden());
    }

    @Test
    void testCreateAssetRejectsBlankName() throws Exception {
        Asset blank = sampleAsset();
        blank.setAssetName("  ");

        mockMvc.perform(post("/api/assets")
                .sessionAttr("role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(blank)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateAsset() throws Exception {
        Asset updated = sampleAsset();
        updated.setStatus("RETIRED");
        when(service.updateAsset(eq(1L), any(Asset.class))).thenReturn(updated);

        mockMvc.perform(put("/api/assets/1")
                .sessionAttr("role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("RETIRED"));
    }

    @Test
    void testUpdateAssetNotFound() throws Exception {
        when(service.updateAsset(eq(99L), any(Asset.class)))
            .thenThrow(new RuntimeException("Asset record not found"));

        mockMvc.perform(put("/api/assets/99")
                .sessionAttr("role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleAsset())))
            .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteAsset() throws Exception {
        mockMvc.perform(delete("/api/assets/1").sessionAttr("role", "ADMIN"))
            .andExpect(status().isOk());
    }

    @Test
    void testDeleteAssetNotFound() throws Exception {
        org.mockito.Mockito.doThrow(new RuntimeException("Asset record not found"))
            .when(service).deleteAsset(99L);

        mockMvc.perform(delete("/api/assets/99").sessionAttr("role", "ADMIN"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteAssetRejectsUnauthorizedRole() throws Exception {
        mockMvc.perform(delete("/api/assets/1").sessionAttr("role", "TEACHER"))
            .andExpect(status().isForbidden());
    }
}

