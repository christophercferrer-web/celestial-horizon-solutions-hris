package com.sms.main.people.controller;

import com.sms.main.people.entity.PayAmount;
import com.sms.main.people.service.PayAmountService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin
public class PayAmountController {

    private final PayAmountService service;

    public PayAmountController(PayAmountService service) {
        this.service = service;
    }

    @PostMapping
    public PayAmount create(@RequestBody PayAmount p) {
        return service.create(p);
    }

    @GetMapping
    public List<PayAmount> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public PayAmount getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public PayAmount update(@PathVariable Long id, @RequestBody PayAmount p) {
        return service.update(id, p);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
    
}