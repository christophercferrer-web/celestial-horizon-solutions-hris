package com.sms.main.finance.repository;

import com.sms.main.finance.entity.Asset;
import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AssetRepositoryTest {

    @Autowired
    private AssetRepository assetRepository;

    private Asset sampleAsset(String tag, String name) {
        Asset asset = new Asset();
        asset.setAssetName(name);
        asset.setAssetType("Computer");
        asset.setCategory("PHYSICAL");
        asset.setAssetTag(tag);
        asset.setStatus("IN_USE");
        asset.setPurchaseCost(new BigDecimal("25000.00"));
        asset.setCurrentValue(new BigDecimal("18000.00"));
        return asset;
    }

    @Test
    void testSaveAndFindRoundTrip() {
        // Arrange
        Asset saved = assetRepository.save(sampleAsset("SCA-IT-001", "Dell Desktop Computer"));

        // Act — use the generated id: rolled-back inserts from other tests in
        // this context advance the identity sequence, so id 1 is not guaranteed
        Optional<Asset> found = assetRepository.findById(saved.getId());

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().getAssetTag()).isEqualTo("SCA-IT-001");
        assertThat(found.get().getAssetName()).isEqualTo("Dell Desktop Computer");
        assertThat(found.get().getPurchaseCost()).isEqualByComparingTo("25000.00");
    }

    @Test
    void testFindByAssetTag() {
        // Arrange
        assetRepository.saveAll(java.util.Arrays.asList(
            sampleAsset("SCA-IT-001", "Dell Desktop Computer"),
            sampleAsset("SCA-FA-001", "Office Chair")));

        // Act
        java.util.List<Asset> result = assetRepository.findByAssetTag("SCA-IT-001");

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAssetName()).isEqualTo("Dell Desktop Computer");
    }

    @Test
    void testExistsByAssetTag() {
        // Arrange
        assetRepository.save(sampleAsset("SCA-IT-001", "Dell Desktop Computer"));

        // Assert
        assertThat(assetRepository.existsByAssetTag("SCA-IT-001")).isTrue();
        assertThat(assetRepository.existsByAssetTag("SCA-IT-999")).isFalse();
    }
}
