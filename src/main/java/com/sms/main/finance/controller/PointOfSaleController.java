package com.sms.main.finance.controller;

import com.sms.main.finance.entity.PointOfSale;
import com.sms.main.finance.service.PointOfSaleService;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pos")
public class PointOfSaleController {

    private final PointOfSaleService service;

    public PointOfSaleController(PointOfSaleService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> addPointOfSale(@RequestBody PointOfSale pos) {
        try {
            PointOfSale saved = service.addPointOfSale(pos);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<Page<PointOfSale>> getAllPos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.findAll(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PointOfSale> getPosById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePointOfSale(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        try {
            PointOfSale updated = service.updatePointOfSale(id, updates);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> removePointOfSale(@PathVariable Long id) {
        try {
            service.removePointOfSale(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

}