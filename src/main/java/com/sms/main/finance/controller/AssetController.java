package com.sms.main.finance.controller;

import com.sms.main.finance.entity.Asset;
import com.sms.main.finance.service.AssetService;
import com.sms.main.people.controller.LeaveController;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

// School asset register: full CRUD for the roles that manage asset and
// financial records (ADMIN, ACCOUNTANT, FINANCE, PRINCIPAL). The page guard lives in
// auth.js; the controller also checks the session role on every endpoint,
// matching LeaveController.
@RestController
@RequestMapping("/api/assets")
public class AssetController {

    // Same role set that manages payroll/financial records: assets carry
    // purchase cost, current value and vendor data, so finance roles share
    // access with ADMIN, as well as the PRINCIPAL role.
    private static final Set<String> ALLOWED_ROLES = Set.of("ADMIN", "ACCOUNTANT", "FINANCE", "PRINCIPAL");

    private final AssetService service;

    public AssetController(AssetService service) {
        this.service = service;
    }

    // READ — all assets (paginated; the page filters client-side)
    @GetMapping
    public ResponseEntity<Page<Asset>> getAllAssets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {

        if (!isAuthorized(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getAllAssets(PageRequest.of(page, size)));
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<Asset> getAssetById(
            @PathVariable Long id, HttpSession session) {

        if (!isAuthorized(session)) {
            return ResponseEntity.status(403).build();
        }
        try {
            return ResponseEntity.ok(service.getAssetById(id));
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    // CREATE
    @PostMapping
    public ResponseEntity<?> createAsset(
            @RequestBody Asset asset, HttpSession session) {

        if (!isAuthorized(session)) {
            return ResponseEntity.status(403).build();
        }
        if (asset.getAssetName() == null || asset.getAssetName().isBlank()) {
            return ResponseEntity.badRequest().body("Asset name is required");
        }
        try {
            return ResponseEntity.ok(service.createAsset(asset));
        } catch (RuntimeException ex) {
            // Surface the unique-tag collision as a client error instead of a 500
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    // UPDATE — all fields are editable through this endpoint
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAsset(
            @PathVariable Long id, @RequestBody Asset updated, HttpSession session) {

        if (!isAuthorized(session)) {
            return ResponseEntity.status(403).build();
        }
        if (updated.getAssetName() == null || updated.getAssetName().isBlank()) {
            return ResponseEntity.badRequest().body("Asset name is required");
        }
        try {
            return ResponseEntity.ok(service.updateAsset(id, updated));
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id, HttpSession session) {

        if (!isAuthorized(session)) {
            return ResponseEntity.status(403).build();
        }
        try {
            service.deleteAsset(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    private static boolean isAuthorized(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return role != null && ALLOWED_ROLES.contains(role);
    }
}
