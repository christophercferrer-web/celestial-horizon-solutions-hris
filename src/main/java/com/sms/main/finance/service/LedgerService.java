package com.sms.main.finance.service;

import com.sms.main.finance.entity.AccountType;
import com.sms.main.finance.entity.ChartAccount;
import com.sms.main.finance.entity.JournalEntry;
import com.sms.main.finance.entity.JournalLine;
import com.sms.main.finance.repository.JournalEntryRepository;
import com.sms.main.finance.repository.JournalLineRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class LedgerService {

    private final ChartAccountService chartAccountService;
    private final JournalLineRepository lineRepository;
    private final com.sms.main.finance.repository.JournalEntryRepository entryRepository;

    public LedgerService(ChartAccountService chartAccountService,
                          JournalLineRepository lineRepository,
                          com.sms.main.finance.repository.JournalEntryRepository entryRepository) {
        this.chartAccountService = chartAccountService;
        this.lineRepository = lineRepository;
        this.entryRepository = entryRepository;
    }

    public List<Map<String, Object>> getTrialBalance(LocalDate startDate, LocalDate endDate) {
        List<ChartAccount> accounts = chartAccountService.getActiveAccounts();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ChartAccount account : accounts) {
            BigDecimal debit = lineRepository.sumDebitsByAccount(account.getCode(), startDate, endDate);
            BigDecimal credit = lineRepository.sumCreditsByAccount(account.getCode(), startDate, endDate);
            if (debit.compareTo(BigDecimal.ZERO) != 0 || credit.compareTo(BigDecimal.ZERO) != 0) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("accountCode", account.getCode());
                row.put("accountName", account.getName());
                row.put("accountType", account.getAccountType().name());
                row.put("debit", debit);
                row.put("credit", credit);
                row.put("balance", debit.subtract(credit));
                rows.add(row);
            }
        }
        return rows;
    }

    public Map<String, Object> getIncomeStatement(LocalDate startDate, LocalDate endDate) {
        List<ChartAccount> accounts = chartAccountService.getActiveAccounts();
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        List<Map<String, Object>> revenueRows = new ArrayList<>();
        List<Map<String, Object>> expenseRows = new ArrayList<>();
        for (ChartAccount account : accounts) {
            BigDecimal debit = lineRepository.sumDebitsByAccount(account.getCode(), startDate, endDate);
            BigDecimal credit = lineRepository.sumCreditsByAccount(account.getCode(), startDate, endDate);
            if (account.getAccountType() == AccountType.REVENUE && credit.compareTo(BigDecimal.ZERO) != 0) {
                BigDecimal net = credit.subtract(debit);
                totalRevenue = totalRevenue.add(net);
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("accountCode", account.getCode());
                row.put("accountName", account.getName());
                row.put("amount", net);
                revenueRows.add(row);
            } else if (account.getAccountType() == AccountType.EXPENSE && debit.compareTo(BigDecimal.ZERO) != 0) {
                BigDecimal net = debit.subtract(credit);
                totalExpense = totalExpense.add(net);
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("accountCode", account.getCode());
                row.put("accountName", account.getName());
                row.put("amount", net);
                expenseRows.add(row);
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("revenue", revenueRows);
        result.put("expenses", expenseRows);
        result.put("totalRevenue", totalRevenue);
        result.put("totalExpense", totalExpense);
        result.put("netIncome", totalRevenue.subtract(totalExpense));
        return result;
    }

    public Map<String, Object> getBalanceSheet(LocalDate asOfDate) {
        List<ChartAccount> accounts = chartAccountService.getActiveAccounts();
        BigDecimal totalAssets = BigDecimal.ZERO;
        BigDecimal totalLiabilities = BigDecimal.ZERO;
        BigDecimal totalEquity = BigDecimal.ZERO;
        List<Map<String, Object>> assetRows = new ArrayList<>();
        List<Map<String, Object>> liabilityRows = new ArrayList<>();
        List<Map<String, Object>> equityRows = new ArrayList<>();
        LocalDate startDate = LocalDate.of(1900, 1, 1);
        for (ChartAccount account : accounts) {
            BigDecimal debit = lineRepository.sumDebitsByAccount(account.getCode(), startDate, asOfDate);
            BigDecimal credit = lineRepository.sumCreditsByAccount(account.getCode(), startDate, asOfDate);
            AccountType type = account.getAccountType();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("accountCode", account.getCode());
            row.put("accountName", account.getName());
            if (type == AccountType.ASSET) {
                BigDecimal balance = debit.subtract(credit);
                if (balance.compareTo(BigDecimal.ZERO) != 0) {
                    totalAssets = totalAssets.add(balance);
                    row.put("balance", balance);
                    assetRows.add(row);
                }
            } else if (type == AccountType.LIABILITY) {
                BigDecimal balance = credit.subtract(debit);
                if (balance.compareTo(BigDecimal.ZERO) != 0) {
                    totalLiabilities = totalLiabilities.add(balance);
                    row.put("balance", balance);
                    liabilityRows.add(row);
                }
            } else if (type == AccountType.EQUITY) {
                BigDecimal balance = credit.subtract(debit);
                if (balance.compareTo(BigDecimal.ZERO) != 0) {
                    totalEquity = totalEquity.add(balance);
                    row.put("balance", balance);
                    equityRows.add(row);
                }
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("assets", assetRows);
        result.put("liabilities", liabilityRows);
        result.put("equity", equityRows);
        result.put("totalAssets", totalAssets);
        result.put("totalLiabilities", totalLiabilities);
        result.put("totalEquity", totalEquity);
        result.put("totalLiabilitiesEquity", totalLiabilities.add(totalEquity));
        return result;
    }

    public List<Map<String, Object>> getAccountLedger(String accountCode, LocalDate startDate, LocalDate endDate) {
        List<com.sms.main.finance.entity.JournalLine> lines = lineRepository.findPostedByAccount(accountCode, startDate, endDate);
        List<Map<String, Object>> rows = new ArrayList<>();
        BigDecimal running = BigDecimal.ZERO;
        for (com.sms.main.finance.entity.JournalLine l : lines) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("lineId", l.getId());
            row.put("entryId", l.getJournalEntryId());
            com.sms.main.finance.entity.JournalEntry e = entryRepository.findById(l.getJournalEntryId()).orElse(null);
            row.put("entryNumber", e == null ? "" : e.getEntryNumber());
            row.put("entryDate", e == null ? null : e.getEntryDate());
            row.put("description", l.getDescription());
            row.put("debit", l.getDebit());
            row.put("credit", l.getCredit());
            BigDecimal d = l.getDebit() == null ? BigDecimal.ZERO : l.getDebit();
            BigDecimal c = l.getCredit() == null ? BigDecimal.ZERO : l.getCredit();
            running = running.add(d).subtract(c);
            row.put("runningBalance", running);
            rows.add(row);
        }
        return rows;
    }
}

