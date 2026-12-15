package com.sms.main.finance.repository;

import com.sms.main.finance.entity.BankStatementLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;

public interface BankStatementLineRepository extends JpaRepository<BankStatementLine, Long>, JpaSpecificationExecutor<BankStatementLine> {
    Page<BankStatementLine> findByBankAccountIdAndStatementDateBetween(Long bankAccountId, LocalDate startDate, LocalDate endDate, Pageable pageable);
    Page<BankStatementLine> findByMatchStatus(com.sms.main.finance.entity.BankStatementLine.MatchStatus status, Pageable pageable);
}