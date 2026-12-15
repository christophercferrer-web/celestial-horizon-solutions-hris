package com.sms.main.finance.service;

import com.sms.main.finance.entity.Asset;
import com.sms.main.finance.repository.AssetRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssetService {

    private final AssetRepository repository;

    public AssetService(AssetRepository repository) {
        this.repository = repository;
    }

    public Page<Asset> getAllAssets(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Asset getAssetById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asset record not found"));
    }

    /**
     * Creates a new asset record. Defaults the lifecycle status to NEW when the
     * caller omits it so rows always carry a usable status for the list filters.
     */
    @Transactional
    public Asset createAsset(Asset asset) {
        if (asset.getStatus() == null || asset.getStatus().isBlank()) {
            asset.setStatus("NEW");
        }
        return repository.save(asset);
    }

    /**
     * Updates an existing asset in place. The id is taken from the stored row so
     * a caller cannot re-key the record through the update payload.
     */
    @Transactional
    public Asset updateAsset(Long id, Asset updated) {
        Asset existing = getAssetById(id);

        existing.setAssetName(updated.getAssetName());
        existing.setAssetType(updated.getAssetType());
        existing.setCategory(updated.getCategory());
        existing.setAssetTag(updated.getAssetTag());
        existing.setResponsiblePerson(updated.getResponsiblePerson());
        existing.setLocation(updated.getLocation());
        existing.setStatus(updated.getStatus());
        existing.setPurchaseCost(updated.getPurchaseCost());
        existing.setCurrentValue(updated.getCurrentValue());
        existing.setDepreciation(updated.getDepreciation());
        existing.setPurchaseDate(updated.getPurchaseDate());
        existing.setWarrantyExpiry(updated.getWarrantyExpiry());
        existing.setExpectedLifespan(updated.getExpectedLifespan());
        existing.setDisposalDate(updated.getDisposalDate());
        existing.setVendorName(updated.getVendorName());
        existing.setVendorContact(updated.getVendorContact());
        existing.setServiceAgreement(updated.getServiceAgreement());

        return repository.save(existing);
    }

    @Transactional
    public void deleteAsset(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Asset record not found");
        }
        repository.deleteById(id);
    }
}
