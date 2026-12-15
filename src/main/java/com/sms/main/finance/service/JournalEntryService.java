package com.sms.main.finance.service;

import com.sms.main.finance.dto.JournalEntryHeaderDTO;
import com.sms.main.finance.dto.JournalEntryRequestDTO;
import com.sms.main.finance.dto.JournalLineRequestDTO;
import com.sms.main.finance.entity.JournalEntry;
import com.sms.main.finance.entity.JournalLine;
import com.sms.main.finance.repository.JournalEntryRepository;
import com.sms.main.finance.repository.JournalLineRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JournalEntryService {

    private final JournalEntryRepository entryRepository;
    private final JournalLineRepository lineRepository;
    private final ChartAccountService chartAccountService;

    public JournalEntryService(JournalEntryRepository entryRepository,
                                JournalLineRepository lineRepository,
                                ChartAccountService chartAccountService) {
        this.entryRepository = entryRepository;
        this.lineRepository = lineRepository;
        this.chartAccountService = chartAccountService;
    }

    public Page<JournalEntry> getAllEntries(Pageable pageable) {
        return entryRepository.findAllByOrderByEntryDateDesc(pageable);
    }

    public Page<JournalEntry> searchEntries(String search, String referenceType, String status,
                                             LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return entryRepository.search(search, referenceType, status, startDate, endDate, pageable);
    }

    public JournalEntry getEntryById(Long id) {
        return entryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Journal entry not found"));
    }

    public List<JournalLine> getLinesByEntryId(Long entryId) {
        return lineRepository.findByJournalEntryId(entryId);
    }

    @Transactional
    public JournalEntry createEntry(JournalEntryRequestDTO request, String createdBy) {
        if (request == null || request.getEntry() == null) {
            throw new RuntimeException("Journal entry header is required");
        }
        JournalEntryHeaderDTO header = request.getEntry();
        if (header.getEntryDate() == null) {
            throw new RuntimeException("Entry date is required");
        }

        JournalEntry entry = new JournalEntry();
        entry.setEntryDate(header.getEntryDate());
        entry.setReferenceType(header.getReferenceType());
        entry.setReferenceId(header.getReferenceId());
        entry.setReferenceCode(header.getReferenceCode());
        entry.setMemo(header.getMemo());

        List<JournalLine> lines = new ArrayList<>();
        if (request.getLines() != null) {
            for (JournalLineRequestDTO lineRequest : request.getLines()) {
                if (lineRequest == null) continue;
                JournalLine line = new JournalLine();
                line.setAccountCode(lineRequest.getAccountCode());
                line.setDebit(lineRequest.getDebit());
                line.setCredit(lineRequest.getCredit());
                line.setDescription(lineRequest.getDescription());
                lines.add(line);
            }
        }

        return createEntry(entry, lines, createdBy);
    }

    @Transactional
    public JournalEntry createEntry(JournalEntry entry, List<JournalLine> lines, String createdBy) {
        if (lines == null || lines.size() < 2) {
            throw new RuntimeException("A journal entry requires at least two lines");
        }

        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        for (JournalLine line : lines) {
            if (line.getAccountCode() == null || line.getAccountCode().isBlank()) {
                throw new RuntimeException("Each line must have an account code");
            }
            if (chartAccountService.getAccountByCode(line.getAccountCode()).isEmpty()) {
                throw new RuntimeException("Account not found: " + line.getAccountCode());
            }
            if (line.getDebit() != null) totalDebit = totalDebit.add(line.getDebit());
            if (line.getCredit() != null) totalCredit = totalCredit.add(line.getCredit());
        }

        if (totalDebit.compareTo(BigDecimal.ZERO) == 0 && totalCredit.compareTo(BigDecimal.ZERO) == 0) {
            throw new RuntimeException("Entry must have at least one non-zero amount");
        }
        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new RuntimeException("Total debits (" + totalDebit + ") must equal total credits (" + totalCredit + ")");
        }

        entry.setEntryNumber(generateEntryNumber(entry.getEntryDate()));
        entry.setTotalDebit(totalDebit);
        entry.setTotalCredit(totalCredit);
        entry.setStatus("POSTED");
        entry.setCreatedBy(createdBy);
        entry.setCreatedDate(LocalDateTime.now());

        JournalEntry saved = entryRepository.save(entry);

        for (JournalLine line : lines) {
            line.setJournalEntryId(saved.getId());
            if (line.getDebit() == null) line.setDebit(BigDecimal.ZERO);
            if (line.getCredit() == null) line.setCredit(BigDecimal.ZERO);
            lineRepository.save(line);
        }

        return saved;
    }

    @Transactional
    public JournalEntry voidEntry(Long id) {
        JournalEntry entry = getEntryById(id);
        if ("VOID".equals(entry.getStatus())) {
            throw new RuntimeException("Entry is already voided");
        }
        entry.setStatus("VOID");
        return entryRepository.save(entry);
    }

    private String generateEntryNumber(LocalDate date) {
        int year = date != null ? date.getYear() : LocalDate.now().getYear();
        // Sequence survives restarts: bumps past the highest existing number
        // for the year so POSTED history can never collide.
        long seq = entryRepository.findAll().stream()
                .map(JournalEntry::getEntryNumber)
                .filter(n -> n != null && n.startsWith("JE-" + year + "-"))
                .map(n -> { try { return Long.parseLong(n.substring(8)); } catch (NumberFormatException ex) { return 0L; } })
                .max(Long::compareTo)
                .orElse(0L) + 1;
        String candidate = String.format("JE-%d-%04d", year, seq);
        // Extremely rare collision (e.g. voided number reuse) — keep bumping.
        while (entryRepository.findByEntryNumber(candidate).isPresent()) {
            candidate = String.format("JE-%d-%04d", year, ++seq);
        }
        return candidate;
    }
}
