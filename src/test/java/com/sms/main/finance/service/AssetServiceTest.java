package com.sms.main.finance.service;

import com.sms.main.finance.entity.Asset;
import com.sms.main.finance.repository.AssetRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class AssetServiceTest {

    @Mock
    private AssetRepository repository;

    @InjectMocks
    private AssetService service;

    private Asset sampleAsset;

    @BeforeEach
    void setUp() {
        sampleAsset = new Asset();
        sampleAsset.setId(1L);
        sampleAsset.setAssetName("Dell Desktop Computer");
        sampleAsset.setAssetType("Computer");
        sampleAsset.setCategory("PHYSICAL");
        sampleAsset.setAssetTag("SCA-IT-001");
        sampleAsset.setResponsiblePerson("Cruz, Maria");
        sampleAsset.setLocation("Computer Lab 1");
        sampleAsset.setStatus("IN_USE");
        sampleAsset.setPurchaseCost(new BigDecimal("25000.00"));
        sampleAsset.setCurrentValue(new BigDecimal("18000.00"));
        sampleAsset.setDepreciation(new BigDecimal("7000.00"));
        sampleAsset.setPurchaseDate(LocalDate.of(2024, 6, 1));
        sampleAsset.setWarrantyExpiry(LocalDate.of(2027, 6, 1));
        sampleAsset.setExpectedLifespan("5 years");
        sampleAsset.setVendorName("Tech Supplies Inc.");
    }

    @Test
    void testGetAllAssets() {
        when(repository.findAll(any(PageRequest.class)))
            .thenReturn(new PageImpl<>(List.of(sampleAsset)));

        Page<Asset> result = service.getAllAssets(PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());
        assertEquals("SCA-IT-001", result.getContent().get(0).getAssetTag());
    }

    @Test
    void testGetAssetByIdFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleAsset));

        Asset result = service.getAssetById(1L);

        assertEquals(1L, result.getId());
        assertEquals("SCA-IT-001", result.getAssetTag());
    }

    @Test
    void testGetAssetByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getAssetById(99L));
        assertEquals("Asset record not found", ex.getMessage());
    }

    @Test
    void testCreateAssetDefaultsStatusToNew() {
        Asset input = new Asset();
        input.setAssetName("Office Chair");
        input.setCategory("PHYSICAL");

        when(repository.save(any(Asset.class))).thenAnswer(inv -> inv.getArgument(0));

        Asset result = service.createAsset(input);

        assertEquals("NEW", result.getStatus());
        assertEquals("Office Chair", result.getAssetName());
    }

    @Test
    void testCreateAssetKeepsProvidedStatus() {
        sampleAsset.setStatus("IN_USE");

        when(repository.save(any(Asset.class))).thenAnswer(inv -> inv.getArgument(0));

        Asset result = service.createAsset(sampleAsset);

        assertEquals("IN_USE", result.getStatus());
    }

    @Test
    void testUpdateAsset() {
        Asset existing = new Asset();
        existing.setId(1L);
        existing.setAssetName("Old Name");
        existing.setStatus("NEW");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Asset.class))).thenAnswer(inv -> inv.getArgument(0));

        Asset updated = new Asset();
        updated.setAssetName("New Name");
        updated.setStatus("IN_USE");
        updated.setLocation("Room 2");

        Asset result = service.updateAsset(1L, updated);

        assertEquals(1L, result.getId());
        assertEquals("New Name", result.getAssetName());
        assertEquals("IN_USE", result.getStatus());
        assertEquals("Room 2", result.getLocation());
    }

    @Test
    void testUpdateAssetNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.updateAsset(99L, new Asset()));
        assertEquals("Asset record not found", ex.getMessage());
    }

    @Test
    void testDeleteAsset() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteAsset(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteAssetNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.deleteAsset(99L));
        assertEquals("Asset record not found", ex.getMessage());
    }
}
