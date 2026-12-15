package com.sms.main.finance.controller;

import com.sms.main.finance.dto.TuitionCalculationResult;
import com.sms.main.finance.entity.TuitionFee;
import com.sms.main.finance.entity.TuitionRequest;
import com.sms.main.finance.service.TuitionFeeService;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tuition-fees")
public class TuitionFeeController {

    private final TuitionFeeService tuitionFeeService;

    TuitionFeeController(TuitionFeeService tuitionFeeService) {
        this.tuitionFeeService = tuitionFeeService;
    }

    // GET all tuition fees (paged)
    @GetMapping
    public Page<TuitionFee> getAllTuitionFees(Pageable pageable) {
        return tuitionFeeService.getAllTuitionFees(pageable);
    }

    // GET tuition fee by ID
    @GetMapping("/{id}")
    public TuitionFee getTuitionFeeById(@PathVariable Long id) {
        return tuitionFeeService.getTuitionFeeById(id);
    }

    // PUT update tuition fee
    @PutMapping("/{id}")
    public TuitionFee updateTuitionFee(@PathVariable Long id, @RequestBody TuitionFee updatedFee) {
        return tuitionFeeService.updateTuitionFee(id, updatedFee);
    }

    @PutMapping("/{id}/increase")
    public TuitionFee applyIncrease(@PathVariable Long id, @RequestParam double percentIncrease) {
        return tuitionFeeService.applyIncrease(id, percentIncrease);
    }

    @PostMapping("/calculate")
    public TuitionCalculationResult preview(@RequestBody TuitionRequest request) {
        return tuitionFeeService.calculatePreview(request);
    }

    @PostMapping("/calculate-and-apply")
    public List<TuitionFee> calculateAndApplyAll(@RequestBody TuitionRequest request) {
        return tuitionFeeService.calculateAndApplyAll(request);
    }

    @GetMapping("/applied-requests")
    public List<TuitionRequest> getAppliedRequests() {
        return tuitionFeeService.getAppliedRequests();
    }

    // Restores the tuition fee table to the state it held before this update was
    // applied. Returns 404 when no snapshot was recorded for it.
    @PostMapping("/applied-requests/{id}/revert")
    public ResponseEntity<?> revertToRequest(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(tuitionFeeService.revertToRequest(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    
}