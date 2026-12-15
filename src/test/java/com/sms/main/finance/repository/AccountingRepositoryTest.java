package com.sms.main.finance.repository;

import com.sms.main.finance.entity.AccountType;
import com.sms.main.finance.entity.ChartAccount;
import com.sms.main.finance.entity.JournalEntry;
import com.sms.main.finance.entity.JournalLine;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class AccountingRepositoryTest {

    @Autowired
    private ChartAccountRepository chartAccountRepository;

    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private JournalLineRepository journalLineRepository;

    @Test
    void testChartAccountRoundTrip() {
        ChartAccount a = new ChartAccount();
        a.setCode("1000");
        a.setName("Cash on Hand");
        a.setAccountType(AccountType.ASSET);
        a.setIsActive(true);
        ChartAccount saved = chartAccountRepository.save(a);

        assertThat(saved.getId()).isNotNull();
        assertThat(chartAccountRepository.findByCode("1000")).isPresent();
        assertThat(chartAccountRepository.existsByCode("1000")).isTrue();
        assertThat(chartAccountRepository.existsByCode("9999")).isFalse();
    }

    @Test
    void testJournalEntryRoundTripWithLines() {
        JournalEntry e = new JournalEntry();
        e.setEntryNumber("JE-2026-0001");
        e.setEntryDate(LocalDate.of(2026, 1, 15));
        e.setReferenceType("MANUAL");
        e.setMemo("Test");
        e.setTotalDebit(new BigDecimal("500.00"));
        e.setTotalCredit(new BigDecimal("500.00"));
        e.setStatus("POSTED");
        JournalEntry saved = journalEntryRepository.save(e);

        JournalLine d = new JournalLine();
        d.setJournalEntryId(saved.getId());
        d.setAccountCode("1000");
        d.setDebit(new BigDecimal("500.00"));
        d.setCredit(BigDecimal.ZERO);
        journalLineRepository.save(d);

        JournalLine c = new JournalLine();
        c.setJournalEntryId(saved.getId());
        c.setAccountCode("4100");
        c.setDebit(BigDecimal.ZERO);
        c.setCredit(new BigDecimal("500.00"));
        journalLineRepository.save(c);

        assertThat(journalEntryRepository.findByEntryNumber("JE-2026-0001")).isPresent();
        List<JournalLine> lines = journalLineRepository.findByJournalEntryId(saved.getId());
        assertThat(lines).hasSize(2);
        assertThat(journalLineRepository.sumDebitsByAccount("1000", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)))
            .isEqualByComparingTo("500.00");
        assertThat(journalLineRepository.sumCreditsByAccount("4100", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)))
            .isEqualByComparingTo("500.00");
    }
}
