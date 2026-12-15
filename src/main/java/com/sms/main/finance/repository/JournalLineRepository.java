package com.sms.main.finance.repository;

import com.sms.main.finance.entity.JournalEntry;
import com.sms.main.finance.entity.JournalLine;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JournalLineRepository extends JpaRepository<JournalLine, Long> {

    List<JournalLine> findByJournalEntryId(Long journalEntryId);

    String POSTED_IN_RANGE = "j.journalEntryId IN " +
            "(SELECT e.id FROM JournalEntry e WHERE e.status = 'POSTED' " +
            "AND e.entryDate BETWEEN :startDate AND :endDate)";

    @Query("SELECT COALESCE(SUM(j.debit), 0) FROM JournalLine j " +
           "WHERE j.accountCode = :accountCode AND " + POSTED_IN_RANGE)
    BigDecimal sumDebitsByAccount(@Param("accountCode") String accountCode,
                                  @Param("startDate") LocalDate startDate,
                                  @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(j.credit), 0) FROM JournalLine j " +
           "WHERE j.accountCode = :accountCode AND " + POSTED_IN_RANGE)
    BigDecimal sumCreditsByAccount(@Param("accountCode") String accountCode,
                                    @Param("startDate") LocalDate startDate,
                                    @Param("endDate") LocalDate endDate);

    @Query("SELECT j FROM JournalLine j WHERE j.accountCode = :accountCode AND " + POSTED_IN_RANGE +
           " ORDER BY j.journalEntryId ASC, j.id ASC")
    List<JournalLine> findPostedByAccount(@Param("accountCode") String accountCode,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);
}

