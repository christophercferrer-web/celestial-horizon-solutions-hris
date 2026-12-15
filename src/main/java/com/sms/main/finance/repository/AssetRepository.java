package com.sms.main.finance.repository;

import com.sms.main.finance.entity.Asset;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetRepository extends JpaRepository<Asset, Long> {

    List<Asset> findByAssetTag(String assetTag);

    boolean existsByAssetTag(String assetTag);
}
