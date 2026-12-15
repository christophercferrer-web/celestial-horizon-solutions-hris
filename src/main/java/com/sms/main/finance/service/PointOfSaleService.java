package com.sms.main.finance.service;

import com.sms.main.finance.entity.PointOfSale;
import com.sms.main.finance.repository.PointOfSaleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@SuppressWarnings("null")
public class PointOfSaleService {

    private final PointOfSaleRepository repository;

    public PointOfSaleService(PointOfSaleRepository repository) {
        this.repository = repository;
    }

    public PointOfSale addPointOfSale(PointOfSale pos) {
        if (repository.existsByCode(pos.getCode())) {
            throw new IllegalArgumentException("POS with code already exists: " + pos.getCode());
        }
        return repository.save(pos); // returns entity with generated id
    }

    public PointOfSale updatePointOfSale(Long id, Map<String, Object> updates) {
        PointOfSale pos = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("POS not found"));

        if (updates.containsKey("code")) {
            String code = updates.get("code").toString().trim();
            if (code.isEmpty()) {
                throw new IllegalArgumentException("Code is required");
            }
            if (!code.equals(pos.getCode()) && repository.existsByCodeAndIdNot(code, id)) {
                throw new IllegalArgumentException("POS with code already exists: " + code);
            }
            pos.setCode(code);
        }

        if (updates.containsKey("accountName")) {
            String accountName = updates.get("accountName").toString().trim();
            if (accountName.isEmpty()) {
                throw new IllegalArgumentException("Account name is required");
            }
            pos.setAccountName(accountName);
        }

        if (updates.containsKey("amount")) {
            pos.setAmount(Double.valueOf(updates.get("amount").toString()));
        }
        // add other fields if needed

        return repository.save(pos);
    }

    public void removePointOfSale(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("POS not found with id: " + id);
        }
        repository.deleteById(id);
    }

    public Optional<PointOfSale> findById(Long id) {
        return repository.findById(id);
    }

    public Page<PointOfSale> findAll(int page, int size) {
        return repository.findAll(PageRequest.of(page, size));
    }

}