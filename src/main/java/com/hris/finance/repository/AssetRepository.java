package com.hris.finance.repository;

import com.hris.finance.entity.Asset;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetRepository extends JpaRepository<Asset, Long> {

    List<Asset> findByAssetTag(String assetTag);

    boolean existsByAssetTag(String assetTag);

}