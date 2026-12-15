package com.sms.main.people.service;

import com.sms.main.people.entity.CreditDebitReference;
import com.sms.main.people.repository.CreditDebitReferenceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@SuppressWarnings("null")
public class CreditDebitReferenceService {

    private final CreditDebitReferenceRepository repository;

    public CreditDebitReferenceService(CreditDebitReferenceRepository repository) {
        this.repository = repository;
    }

    public CreditDebitReference add(CreditDebitReference reference) {
        String code = reference.getAccountCode() == null ? "" : reference.getAccountCode().trim();
        if (code.isEmpty()) {
            throw new IllegalArgumentException("Account code is required");
        }
        if (repository.existsByAccountCode(code)) {
            throw new IllegalArgumentException("Account code already exists: " + code);
        }
        reference.setAccountCode(code);
        if (reference.getAccountName() != null) {
            reference.setAccountName(reference.getAccountName().trim());
        }
        if (reference.getStatus() != null) {
            reference.setStatus(reference.getStatus().trim());
        }
        return repository.save(reference);
    }

    public CreditDebitReference update(Long id, Map<String, Object> updates) {
        CreditDebitReference reference = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Reference not found"));

        if (updates.containsKey("accountCode")) {
            String code = updates.get("accountCode").toString().trim();
            if (code.isEmpty()) {
                throw new IllegalArgumentException("Account code is required");
            }
            if (!code.equals(reference.getAccountCode()) && repository.existsByAccountCodeAndIdNot(code, id)) {
                throw new IllegalArgumentException("Account code already exists: " + code);
            }
            reference.setAccountCode(code);
        }

        if (updates.containsKey("accountName")) {
            reference.setAccountName(updates.get("accountName").toString().trim());
        }

        if (updates.containsKey("status")) {
            reference.setStatus(updates.get("status").toString().trim());
        }

        return repository.save(reference);
    }

    public void remove(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Reference not found with id: " + id);
        }
        repository.deleteById(id);
    }

    public Optional<CreditDebitReference> findById(Long id) {
        return repository.findById(id);
    }

    public Page<CreditDebitReference> findAll(int page, int size) {
        return repository.findAll(PageRequest.of(page, size));
    }

}