package com.sms.main.finance.service;

import com.sms.main.finance.dto.BankStatementLineDTO;
import com.sms.main.finance.dto.BankStatementLineRequestDTO;
import com.sms.main.finance.entity.BankStatementLine;
import com.sms.main.finance.repository.BankAccountRepository;
import com.sms.main.finance.repository.BankStatementLineRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BankStatementLineService {

    private final BankStatementLineRepository repository;
    private final BankAccountRepository bankAccountRepository;
    private final BankAccountService bankAccountService;

    public BankStatementLineService(BankStatementLineRepository repository,
                                     BankAccountRepository bankAccountRepository,
                                     BankAccountService bankAccountService) {
        this.repository = repository;
        this.bankAccountRepository = bankAccountRepository;
        this.bankAccountService = bankAccountService;
    }

    public Page<BankStatementLineDTO> search(Long bankAccountId, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        Page<BankStatementLine> page = repository.findByBankAccountIdAndStatementDateBetween(
                bankAccountId, startDate, endDate, pageable);
        return page.map(this::toDto);
    }

    public List<BankStatementLineDTO> getUnmatched() {
        return repository.findByMatchStatus(com.sms.main.finance.entity.BankStatementLine.MatchStatus.UNMATCHED,
                org.springframework.data.domain.Pageable.unpaged()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public BankStatementLineDTO getById(Long id) {
        BankStatementLine line = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank statement line not found"));
        return toDto(line);
    }

    @Transactional
    public BankStatementLineDTO create(BankStatementLineRequestDTO request) {
        BankStatementLine line = new BankStatementLine();
        line.setBankAccountId(request.getBankAccountId());
        line.setStatementDate(request.getStatementDate());
        line.setDescription(request.getDescription());
        line.setReferenceCode(request.getReferenceCode());
        line.setDebitAmount(request.getDebitAmount() != null ? request.getDebitAmount() : BigDecimal.ZERO);
        line.setCreditAmount(request.getCreditAmount() != null ? request.getCreditAmount() : BigDecimal.ZERO);
        line.setMatchStatus(com.sms.main.finance.entity.BankStatementLine.MatchStatus.UNMATCHED);
        return toDto(repository.save(line));
    }

    @Transactional
    public BankStatementLineDTO matchToJournalEntry(Long lineId, Long journalEntryId) {
        BankStatementLine line = repository.findById(lineId)
                .orElseThrow(() -> new RuntimeException("Bank statement line not found"));
        line.setMatchStatus(com.sms.main.finance.entity.BankStatementLine.MatchStatus.MATCHED);
        line.setJournalEntryId(journalEntryId);
        line.setMatchedDate(java.time.LocalDate.now());
        return toDto(repository.save(line));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Bank statement line not found");
        }
        repository.deleteById(id);
    }

    private BankStatementLineDTO toDto(BankStatementLine line) {
        BankStatementLineDTO dto = new BankStatementLineDTO();
        dto.setId(line.getId());
        dto.setBankAccountId(line.getBankAccountId());
        dto.setStatementDate(line.getStatementDate());
        dto.setDescription(line.getDescription());
        dto.setReferenceCode(line.getReferenceCode());
        dto.setDebitAmount(line.getDebitAmount());
        dto.setCreditAmount(line.getCreditAmount());
        dto.setMatchStatus(line.getMatchStatus() != null ? line.getMatchStatus().name() : null);
        dto.setJournalEntryId(line.getJournalEntryId());
        dto.setMatchedDate(line.getMatchedDate());
        return dto;
    }
}