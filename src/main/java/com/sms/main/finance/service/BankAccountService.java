package com.sms.main.finance.service;

import com.sms.main.finance.dto.BankAccountDTO;
import com.sms.main.finance.dto.BankAccountRequestDTO;
import com.sms.main.finance.entity.BankAccount;
import com.sms.main.finance.repository.BankAccountRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BankAccountService {

    private final BankAccountRepository repository;

    public BankAccountService(BankAccountRepository repository) {
        this.repository = repository;
    }

    public Page<BankAccountDTO> search(String name, String code, Pageable pageable) {
        Page<BankAccount> page = repository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                name != null ? name : "", code != null ? code : "", pageable);
        return page.map(this::toDto);
    }

    public List<BankAccountDTO> getActiveAccounts() {
        return repository.findByIsActiveTrue().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public BankAccountDTO getById(Long id) {
        BankAccount account = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank account not found"));
        return toDto(account);
    }

    @Transactional
    public BankAccountDTO create(BankAccountRequestDTO request) {
        if (repository.existsByCode(request.getCode())) {
            throw new RuntimeException("Bank account code already exists: " + request.getCode());
        }
        if (repository.existsByName(request.getName())) {
            throw new RuntimeException("Bank account name already exists: " + request.getName());
        }
        BankAccount account = new BankAccount();
        account.setCode(request.getCode());
        account.setName(request.getName());
        account.setBankName(request.getBankName());
        account.setAccountNumber(request.getAccountNumber());
        account.setCurrentBalance(request.getCurrentBalance() != null ? request.getCurrentBalance() : BigDecimal.ZERO);
        account.setCurrency(request.getCurrency() != null ? request.getCurrency() : "PHP");
        account.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        return toDto(repository.save(account));
    }

    @Transactional
    public BankAccountDTO update(Long id, BankAccountRequestDTO request) {
        BankAccount account = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank account not found"));
        account.setCode(request.getCode());
        account.setName(request.getName());
        account.setBankName(request.getBankName());
        account.setAccountNumber(request.getAccountNumber());
        account.setCurrentBalance(request.getCurrentBalance());
        account.setCurrency(request.getCurrency());
        account.setIsActive(request.getIsActive());
        return toDto(repository.save(account));
    }

    @Transactional
    public void updateBalance(Long id, BigDecimal newBalance) {
        BankAccount account = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank account not found"));
        account.setCurrentBalance(newBalance);
        repository.save(account);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Bank account not found");
        }
        repository.deleteById(id);
    }

    private BankAccountDTO toDto(BankAccount account) {
        BankAccountDTO dto = new BankAccountDTO();
        dto.setId(account.getId());
        dto.setCode(account.getCode());
        dto.setName(account.getName());
        dto.setBankName(account.getBankName());
        dto.setAccountNumber(account.getAccountNumber());
        dto.setCurrentBalance(account.getCurrentBalance());
        dto.setCurrency(account.getCurrency());
        dto.setIsActive(account.getIsActive());
        dto.setCreatedDate(account.getCreatedDate());
        dto.setUpdatedDate(account.getUpdatedDate());
        return dto;
    }
}