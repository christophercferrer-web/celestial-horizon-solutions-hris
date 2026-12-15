package com.sms.main.finance.service;

import com.sms.main.finance.entity.ChartAccount;
import com.sms.main.finance.repository.ChartAccountRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChartAccountService {

    private final ChartAccountRepository repository;

    public ChartAccountService(ChartAccountRepository repository) {
        this.repository = repository;
    }

    public List<ChartAccount> getAllAccounts() {
        return repository.findAll();
    }

    public List<ChartAccount> getActiveAccounts() {
        return repository.findByIsActiveTrue();
    }

    public Optional<ChartAccount> getAccountByCode(String code) {
        return repository.findByCode(code);
    }

    public Optional<ChartAccount> getAccountById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public ChartAccount createAccount(ChartAccount account) {
        if (account.getCode() == null || account.getCode().isBlank()) {
            throw new RuntimeException("Account code is required");
        }
        if (account.getName() == null || account.getName().isBlank()) {
            throw new RuntimeException("Account name is required");
        }
        if (account.getAccountType() == null) {
            throw new RuntimeException("Account type is required");
        }
        if (repository.existsByCode(account.getCode())) {
            throw new RuntimeException("Account code already exists: " + account.getCode());
        }
        if (account.getIsActive() == null) {
            account.setIsActive(true);
        }
        account.setCreatedDate(LocalDateTime.now());
        return repository.save(account);
    }

    @Transactional
    public ChartAccount updateAccount(Long id, ChartAccount updated) {
        ChartAccount existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (updated.getCode() != null && !updated.getCode().isBlank()) {
            if (!existing.getCode().equals(updated.getCode()) && repository.existsByCode(updated.getCode())) {
                throw new RuntimeException("Account code already exists: " + updated.getCode());
            }
            existing.setCode(updated.getCode());
        }
        if (updated.getName() != null && !updated.getName().isBlank()) {
            existing.setName(updated.getName());
        }
        if (updated.getAccountType() != null) {
            existing.setAccountType(updated.getAccountType());
        }
        existing.setParentCode(updated.getParentCode());
        existing.setDescription(updated.getDescription());
        if (updated.getIsActive() != null) {
            existing.setIsActive(updated.getIsActive());
        }
        existing.setUpdatedDate(LocalDateTime.now());
        return repository.save(existing);
    }

    @Transactional
    public void deleteAccount(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Account not found");
        }
        repository.deleteById(id);
    }
}
