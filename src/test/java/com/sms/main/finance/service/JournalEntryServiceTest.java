package com.sms.main.finance.service;

import com.sms.main.finance.dto.JournalEntryHeaderDTO;
import com.sms.main.finance.dto.JournalEntryRequestDTO;
import com.sms.main.finance.dto.JournalLineRequestDTO;
import com.sms.main.finance.entity.ChartAccount;
import com.sms.main.finance.entity.JournalEntry;
import com.sms.main.finance.entity.JournalLine;
import com.sms.main.finance.repository.JournalEntryRepository;
import com.sms.main.finance.repository.JournalLineRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class JournalEntryServiceTest {

    @Mock
    private JournalEntryRepository entryRepository;

    @Mock
    private JournalLineRepository lineRepository;

    @Mock
    private ChartAccountService chartAccountService;

    @InjectMocks
    private JournalEntryService service;

    private JournalEntry sampleEntry;

    @BeforeEach
    void setUp() {
        sampleEntry = new JournalEntry();
        sampleEntry.setId(1L);
        sampleEntry.setEntryNumber("JE-2026-0001");
        sampleEntry.setEntryDate(LocalDate.of(2026, 1, 15));
        sampleEntry.setReferenceType("MANUAL");
        sampleEntry.setMemo("Tuition collection");
        sampleEntry.setTotalDebit(new BigDecimal("1000.00"));
        sampleEntry.setTotalCredit(new BigDecimal("1000.00"));
        sampleEntry.setStatus("POSTED");
    }

    private JournalLine line(String code, String debit, String credit) {
        JournalLine l = new JournalLine();
        l.setAccountCode(code);
        l.setDebit(debit == null ? null : new BigDecimal(debit));
        l.setCredit(credit == null ? null : new BigDecimal(credit));
        return l;
    }

    @Test
    void testCreateEntryBalanced() {
        when(chartAccountService.getAccountByCode(any())).thenReturn(Optional.of(new ChartAccount()));
        when(entryRepository.save(any(JournalEntry.class))).thenAnswer(inv -> { JournalEntry e = inv.getArgument(0); e.setId(1L); return e; });
        when(lineRepository.save(any(JournalLine.class))).thenAnswer(inv -> inv.getArgument(0));

        JournalEntry entry = new JournalEntry();
        entry.setEntryDate(LocalDate.of(2026, 1, 15));
        entry.setReferenceType("MANUAL");
        entry.setMemo("Test");

        JournalEntry result = service.createEntry(entry,
            List.of(line("1000", "500.00", null), line("4100", null, "500.00")), "ADMIN");

        assertEquals("POSTED", result.getStatus());
        assertEquals(0, new BigDecimal("500.00").compareTo(result.getTotalDebit()));
        assertEquals(0, new BigDecimal("500.00").compareTo(result.getTotalCredit()));
        assertTrue(result.getEntryNumber().startsWith("JE-2026-"));
    }

    private JournalEntryHeaderDTO header(String entryDate) {
        JournalEntryHeaderDTO h = new JournalEntryHeaderDTO();
        h.setEntryDate(LocalDate.parse(entryDate));
        h.setReferenceType("MANUAL");
        h.setMemo("Test");
        return h;
    }

    private JournalLineRequestDTO lineRequest(String code, String debit, String credit) {
        JournalLineRequestDTO l = new JournalLineRequestDTO();
        l.setAccountCode(code);
        l.setDebit(debit == null ? null : new BigDecimal(debit));
        l.setCredit(credit == null ? null : new BigDecimal(credit));
        return l;
    }

    @Test
    void testCreateEntryFromRequestDto() {
        when(chartAccountService.getAccountByCode(any())).thenReturn(Optional.of(new ChartAccount()));
        when(entryRepository.save(any(JournalEntry.class))).thenAnswer(inv -> { JournalEntry e = inv.getArgument(0); e.setId(7L); return e; });
        when(lineRepository.save(any(JournalLine.class))).thenAnswer(inv -> inv.getArgument(0));

        JournalEntryRequestDTO request = new JournalEntryRequestDTO();
        request.setEntry(header("2026-01-15"));
        request.setLines(List.of(lineRequest("1000", "500.00", null), lineRequest("4100", null, "500.00")));

        JournalEntry result = service.createEntry(request, "ADMIN");

        assertEquals("POSTED", result.getStatus());
        assertEquals(LocalDate.of(2026, 1, 15), result.getEntryDate());
        assertEquals("MANUAL", result.getReferenceType());
        assertEquals("Test", result.getMemo());
        assertEquals(0, new BigDecimal("500.00").compareTo(result.getTotalDebit()));
        assertEquals(0, new BigDecimal("500.00").compareTo(result.getTotalCredit()));

        ArgumentCaptor<JournalLine> lineCaptor = ArgumentCaptor.forClass(JournalLine.class);
        verify(lineRepository, times(2)).save(lineCaptor.capture());
        for (JournalLine saved : lineCaptor.getAllValues()) {
            assertEquals(7L, saved.getJournalEntryId());
        }
    }

    @Test
    void testCreateEntryFromRequestDtoMissingHeaderThrows() {
        JournalEntryRequestDTO request = new JournalEntryRequestDTO();
        request.setLines(List.of(lineRequest("1000", "500.00", null), lineRequest("4100", null, "500.00")));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.createEntry(request, "ADMIN"));
        assertTrue(ex.getMessage().contains("header is required"));
    }

    @Test
    void testCreateEntryFromRequestDtoMissingDateThrows() {
        JournalEntryRequestDTO request = new JournalEntryRequestDTO();
        request.setEntry(new JournalEntryHeaderDTO());
        request.setLines(List.of(lineRequest("1000", "500.00", null), lineRequest("4100", null, "500.00")));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.createEntry(request, "ADMIN"));
        assertTrue(ex.getMessage().contains("Entry date is required"));
    }

    @Test
    void testCreateEntryFromRequestDtoUnbalancedThrows() {
        when(chartAccountService.getAccountByCode(any())).thenReturn(Optional.of(new ChartAccount()));
        JournalEntryRequestDTO request = new JournalEntryRequestDTO();
        request.setEntry(header("2026-01-15"));
        request.setLines(List.of(lineRequest("1000", "500.00", null), lineRequest("4100", null, "400.00")));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.createEntry(request, "ADMIN"));
        assertTrue(ex.getMessage().contains("must equal"));
    }

    @Test
    void testCreateEntryUnbalancedThrows() {
        when(chartAccountService.getAccountByCode(any())).thenReturn(Optional.of(new ChartAccount()));
        JournalEntry entry = new JournalEntry();
        entry.setEntryDate(LocalDate.of(2026, 1, 15));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.createEntry(entry,
            List.of(line("1000", "500.00", null), line("4100", null, "400.00")), "ADMIN"));
        assertTrue(ex.getMessage().contains("must equal"));
    }

    @Test
    void testCreateEntryMissingAccountThrows() {
        when(chartAccountService.getAccountByCode("9999")).thenReturn(Optional.empty());
        JournalEntry entry = new JournalEntry();
        entry.setEntryDate(LocalDate.of(2026, 1, 15));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.createEntry(entry,
            List.of(line("1000", "500.00", null), line("9999", null, "500.00")), "ADMIN"));
        assertTrue(ex.getMessage().contains("9999"));
    }

    @Test
    void testCreateEntryTooFewLines() {
        JournalEntry entry = new JournalEntry();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.createEntry(entry,
            List.of(line("1000", "500.00", null)), "ADMIN"));
        assertTrue(ex.getMessage().contains("at least two lines"));
    }

    @Test
    void testVoidEntry() {
        when(entryRepository.findById(1L)).thenReturn(Optional.of(sampleEntry));
        when(entryRepository.save(any(JournalEntry.class))).thenAnswer(inv -> inv.getArgument(0));
        JournalEntry result = service.voidEntry(1L);
        assertEquals("VOID", result.getStatus());
    }

    @Test
    void testVoidAlreadyVoidThrows() {
        sampleEntry.setStatus("VOID");
        when(entryRepository.findById(1L)).thenReturn(Optional.of(sampleEntry));
        assertThrows(RuntimeException.class, () -> service.voidEntry(1L));
    }

    @Test
    void testGetEntryByIdNotFound() {
        when(entryRepository.findById(99L)).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getEntryById(99L));
        assertEquals("Journal entry not found", ex.getMessage());
    }

    @Test
    void testGetAllEntries() {
        when(entryRepository.findAllByOrderByEntryDateDesc(any(PageRequest.class)))
            .thenReturn(new PageImpl<>(List.of(sampleEntry)));
        Page<JournalEntry> result = service.getAllEntries(PageRequest.of(0, 20));
        assertEquals(1, result.getTotalElements());
    }
}
