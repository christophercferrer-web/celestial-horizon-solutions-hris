package com.sms.main.people.service;

import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import com.sms.main.people.dto.EmployeePayrollEntryDTO;
import com.sms.main.people.dto.EmployeePayrollEntryRequestDTO;
import com.sms.main.people.dto.PayrollCompensationUpdateDTO;
import com.sms.main.people.dto.PayrollDraftBatchDTO;
import com.sms.main.people.dto.PayrollDraftResultDTO;
import com.sms.main.people.dto.PayrollEmployeeDTO;
import com.sms.main.people.dto.PayrollGenerationRequestDTO;
import com.sms.main.people.dto.PayrollLineItemDTO;
import com.sms.main.people.dto.PayrollAlphalistDTO;
import com.sms.main.people.dto.PayrollSummaryDTO;
import com.sms.main.people.entity.EmployeeDetails;
import com.sms.main.people.entity.EmployeePayrollEntry;
import com.sms.main.people.entity.EmployeeLate;
import com.sms.main.people.entity.Loan;
import com.sms.main.people.entity.Payroll;
import com.sms.main.people.entity.PayrollLineItem;
import com.sms.main.people.entity.SubstitutionLate;
import com.sms.main.people.repository.SubstitutionLateRepository;
import com.sms.main.people.repository.EmployeePayrollEntryRepository;
import com.sms.main.people.repository.EmployeeDetailsRepository;
import com.sms.main.people.repository.EmployeeLateRepository;
import com.sms.main.people.repository.LoanRepository;
import com.sms.main.people.repository.PayrollLineItemRepository;
import com.sms.main.people.repository.PayrollRepository;
import com.sms.main.shared.dto.PayslipDTO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@SuppressWarnings("null")
public class PayrollService {

    private static final Logger log = LoggerFactory.getLogger(PayrollService.class);
    private static final double MAX_NON_TAXABLE_13TH_MONTH = 90000.0;

    private final PayrollRepository payrollRepository;

    private final PayrollLineItemRepository payrollLineItemRepository;

    private final UserRepository userRepository;

    private final EmployeeDetailsRepository employeeDetailsRepository;

     private final EmployeePayrollEntryRepository employeePayrollEntryRepository;

    private final LoanRepository loanRepository;

    private final EmployeeLateRepository employeeLateRepository;

    private final SubstitutionLateRepository substitutionLateRepository;

    private static final List<Roles> PAYROLL_ELIGIBLE_ROLES = List.of(
            Roles.ADMIN,
            Roles.ACCOUNTANT,
            Roles.CASHIER,
            Roles.TEACHER,
            Roles.STAFF,
            Roles.FINANCE,
            Roles.MAINTENANCE,
            Roles.NURSE,
            Roles.REGISTRAR,
            Roles.PRINCIPAL,
            Roles.LIBRARIAN,
            Roles.SECRETARY,
            Roles.GUIDANCE
    );

    // Loan programs. The deduction account name on the payslip doubles as the
    // manual-entry name (matched case-insensitively), and program loans carry
    // the matching loanType on every master and PAYMENT receipt row.
    private static final String LOAN_TYPE_SCA = "SCA";
    private static final String LOAN_TYPE_SSS = "SSS";
    private static final String LOAN_TYPE_PERAA = "PERAA";
    private static final String LOAN_TYPE_PAGIBIG = "PAGIBIG";
    private static final String ENTRY_NAME_SCA_LOAN = "SCA Loan";
    private static final String ENTRY_NAME_SSS_LOAN = "SSS Loan";
    private static final String ENTRY_NAME_SSS_SALARY_LOAN = "SSS Salary Loan";
    private static final String ENTRY_NAME_SSS_CALAMITY_LOAN = "SSS Calamity Loan";
    private static final String ENTRY_NAME_SSS_EMERGENCY_LOAN = "SSS Emergency Loan";
    private static final String ENTRY_NAME_PERAA_LOAN = "Peraa Loan";
    private static final String ENTRY_NAME_PAGIBIG_LOAN = "Pag-ibig Loan";
    private static final String ENTRY_NAME_PAGIBIG_SALARY_LOAN = "Pag-ibig Salary Loan";
    private static final String ENTRY_NAME_PAGIBIG_CALAMITY_LOAN = "Pag-ibig Calamity Loan";

    public PayrollService(
            PayrollRepository payrollRepository,
            PayrollLineItemRepository payrollLineItemRepository,
            UserRepository userRepository,
            EmployeeDetailsRepository employeeDetailsRepository,
            EmployeePayrollEntryRepository employeePayrollEntryRepository,
            LoanRepository loanRepository,
            EmployeeLateRepository employeeLateRepository,
            SubstitutionLateRepository substitutionLateRepository
    ) {
        this.payrollRepository = payrollRepository;
        this.payrollLineItemRepository = payrollLineItemRepository;
        this.userRepository = userRepository;
        this.employeeDetailsRepository = employeeDetailsRepository;
        this.employeePayrollEntryRepository = employeePayrollEntryRepository;
        this.loanRepository = loanRepository;
        this.employeeLateRepository = employeeLateRepository;
        this.substitutionLateRepository = substitutionLateRepository;
    }

    public Payroll createPayroll(Payroll payroll) {
        if (payroll.getGrossPay() == null && payroll.getAmount() != null) {
            payroll.setGrossPay(payroll.getAmount());
        }
        if (payroll.getTaxAmount() == null) {
            payroll.setTaxAmount(0.0);
        }
        if (payroll.getNetPay() == null) {
            double gross = payroll.getGrossPay() == null ? 0.0 : payroll.getGrossPay();
            payroll.setNetPay(gross - payroll.getTaxAmount());
        }
        payroll.setAmount(payroll.getNetPay());
        if (payroll.getPaymentDate() == null) {
            payroll.setPaymentDate(LocalDate.now());
        }
        return payrollRepository.save(payroll);
    }

    public Page<Payroll> getPayrolls(int page, int size, String search) {
        if (search != null && !search.isBlank()) {
            return payrollRepository.findByEmployeeNameContainingIgnoreCaseOrderByIdDesc(search, PageRequest.of(page, size));
        }
        return payrollRepository.findAllByOrderByIdDesc(PageRequest.of(page, size));
    }

    public Page<PayrollSummaryDTO> getPayrollSummaries(int page, int size, String search) {
        return getPayrollSummaries(page, size, search, null);
    }

    public Page<PayrollSummaryDTO> getPayrollSummaries(int page, int size, String search, Integer year) {
        List<PayrollSummaryDTO> summaries = payrollRepository.findPayrollSummaries()
                .stream()
                .map(PayrollSummaryDTO::new)
                .filter(summary -> year == null || (summary.getPaymentDate() != null
                        && summary.getPaymentDate().getYear() == year))
                .filter(summary -> matchesSummarySearch(summary, search))
                .toList();

        int total = summaries.size();
        int fromIndex = Math.min(page * size, total);
        int toIndex = Math.min(fromIndex + size, total);
        List<PayrollSummaryDTO> content = summaries.subList(fromIndex, toIndex);
        return new PageImpl<>(content, PageRequest.of(page, size), total);
    }

    public Page<PayrollAlphalistDTO> getPayrollAlphalist(int page, int size, String search, Integer year) {
        List<Payroll> payrolls = year == null
                ? payrollRepository.findAllByOrderByEmployeeNameAsc()
                : payrollRepository.findByYear(year);
        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);

        List<Long> userIds = payrolls.stream()
                .map(Payroll::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, String> tinByUserId = userIds.isEmpty()
                ? Map.of()
                : employeeDetailsRepository.findByUserIdIn(userIds).stream()
                        .filter(details -> details.getUserId() != null)
                        .collect(Collectors.toMap(
                                EmployeeDetails::getUserId,
                                details -> details.getTinNumber() == null ? "" : details.getTinNumber(),
                                (existing, ignored) -> existing));
        List<Long> payrollIds = payrolls.stream()
                .map(Payroll::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, List<PayrollLineItem>> lineItemsByPayrollId = payrollIds.isEmpty()
                ? Map.of()
                : payrollLineItemRepository.findByPayrollIdInOrderByIdAsc(payrollIds).stream()
                        .collect(Collectors.groupingBy(PayrollLineItem::getPayrollId));

        Map<String, PayrollAlphalistDTO> groupedByEmployee = new LinkedHashMap<>();
        Set<String> matchingEmployeeKeys = new HashSet<>();
        Map<String, Double> nonTaxable13thMonthByEmployeeYear = new LinkedHashMap<>();
        List<Payroll> payrollsInChronologicalOrder = payrolls.stream()
                .sorted(Comparator
                        .comparing(Payroll::getPaymentDate, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Payroll::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        for (Payroll payroll : payrollsInChronologicalOrder) {
            String employeeKey = alphalistEmployeeKey(payroll);
            if (normalizedSearch.isEmpty() || (payroll.getEmployeeName() != null
                    && payroll.getEmployeeName().toLowerCase(Locale.ROOT).contains(normalizedSearch))) {
                matchingEmployeeKeys.add(employeeKey);
            }
            int payrollYear = payroll.getPaymentDate() == null
                    ? (year == null ? 0 : year)
                    : payroll.getPaymentDate().getYear();
            String annualKey = employeeKey + "|" + payrollYear;
            double nonTaxable13thMonthUsed = nonTaxable13thMonthByEmployeeYear.getOrDefault(annualKey, 0.0);
            PayrollAlphalistDTO payrollAlphalist = mapToAlphalistDTO(
                    payroll,
                    tinByUserId.get(payroll.getUserId()),
                    lineItemsByPayrollId.getOrDefault(payroll.getId(), List.of()),
                    Math.max(0.0, MAX_NON_TAXABLE_13TH_MONTH - nonTaxable13thMonthUsed));
            nonTaxable13thMonthByEmployeeYear.put(
                    annualKey,
                    nonTaxable13thMonthUsed + payrollAlphalist.getNonTaxable13thMonthPay());
            groupedByEmployee.merge(
                    employeeKey,
                    payrollAlphalist,
                    this::sumAlphalistAmounts);
        }

        List<PayrollAlphalistDTO> employees = groupedByEmployee.entrySet().stream()
                .filter(entry -> matchingEmployeeKeys.contains(entry.getKey()))
                .map(Map.Entry::getValue)
                .sorted(Comparator
                        .comparing((PayrollAlphalistDTO dto) -> lastNameOf(dto.getEmployeeName()),
                                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                        .thenComparing(PayrollAlphalistDTO::getEmployeeName,
                                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
        int fromIndex = Math.min(page * size, employees.size());
        int toIndex = Math.min(fromIndex + size, employees.size());
        return new PageImpl<>(employees.subList(fromIndex, toIndex), PageRequest.of(page, size), employees.size());
    }

    private String alphalistEmployeeKey(Payroll payroll) {
        if (payroll.getUserId() != null) {
            return "user:" + payroll.getUserId();
        }
        if (payroll.getEmployeeNumber() != null && !payroll.getEmployeeNumber().isBlank()) {
            return "employee:" + payroll.getEmployeeNumber().trim().toLowerCase(Locale.ROOT);
        }
        return "name:" + (payroll.getEmployeeName() == null
                ? "" : payroll.getEmployeeName().trim().toLowerCase(Locale.ROOT));
    }

    // Extracts the surname from either "First Last" or "Last, First" so the
    // alphalist can be ordered by surname rather than by the full name string.
    private static String lastNameOf(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "";
        }
        String normalizedName = fullName.trim();
        int commaIndex = normalizedName.indexOf(',');
        if (commaIndex >= 0) {
            return normalizedName.substring(0, commaIndex).trim();
        }
        String[] parts = normalizedName.split("\\s+");
        return parts.length > 0 ? parts[parts.length - 1] : "";
    }

    private PayrollAlphalistDTO sumAlphalistAmounts(
            PayrollAlphalistDTO first, PayrollAlphalistDTO second) {
        return new PayrollAlphalistDTO(
                first.getEmployeeName(),
                first.getTaxIdNumber() == null || first.getTaxIdNumber().isBlank()
                        ? second.getTaxIdNumber() : first.getTaxIdNumber(),
                sum(first.getGrossCompensationIncome(), second.getGrossCompensationIncome()),
                sum(first.getNonTaxable13thMonthPay(), second.getNonTaxable13thMonthPay()),
                sum(first.getNonTaxableSSSPhilHealth(), second.getNonTaxableSSSPhilHealth()),
                sum(first.getNonTaxableDeMinimis(), second.getNonTaxableDeMinimis()),
                sum(first.getTaxable13thMonthPay(), second.getTaxable13thMonthPay()),
                sum(first.getTaxableSalaries(), second.getTaxableSalaries()),
                sum(first.getTaxableIncome(), second.getTaxableIncome()),
                sum(first.getTaxDue(), second.getTaxDue()),
                sum(first.getTaxWithheld(), second.getTaxWithheld()),
                sum(first.getCollectible(), second.getCollectible()));
    }

    private double sum(Double first, Double second) {
        return round2((first == null ? 0.0 : first) + (second == null ? 0.0 : second));
    }

    private PayrollAlphalistDTO mapToAlphalistDTO(
            Payroll payroll,
            String taxIdNumber,
            List<PayrollLineItem> lineItems,
            double remainingNonTaxable13thMonth) {
        double grossCompensation = payroll.getGrossPay() == null ? 0.0 : payroll.getGrossPay();
        double nonTaxable13thMonth = 0.0;
        double nonTaxableSSSPhilHealth = 0.0;
        double nonTaxableDeMinimis = 0.0;
        double taxable13thMonth = 0.0;
        double taxableSalaries = 0.0;

        for (PayrollLineItem item : lineItems) {
            if (item == null || item.getAmount() == null) {
                continue;
            }
            String name = item.getItemName() != null ? item.getItemName().toLowerCase() : "";
            String type = item.getEntryType() != null ? item.getEntryType().toUpperCase() : "";

            if (name.contains("13th month") || name.contains("thirteenth month")) {
                if ("CREDIT".equals(type)) {
                    nonTaxable13thMonth += item.getAmount() == null ? 0.0 : item.getAmount();
                } else {
                    taxable13thMonth += item.getAmount() == null ? 0.0 : item.getAmount();
                }
            } else if (name.contains("sss") || name.contains("philhealth")
                    || name.contains("phic") || name.contains("phil health")) {
                if ("CREDIT".equals(type)) {
                    nonTaxableSSSPhilHealth += item.getAmount() == null ? 0.0 : item.getAmount();
                }
            } else if (name.contains("de minimis") || name.contains("deminimis")) {
                if ("CREDIT".equals(type)) {
                    nonTaxableDeMinimis += item.getAmount() == null ? 0.0 : item.getAmount();
                }
            } else if (name.contains("salary") || name.contains("basic salary")
                    || name.contains("basicpay") || name.contains("allowance")) {
                if ("DEBIT".equals(type)) {
                    taxableSalaries += item.getAmount() == null ? 0.0 : item.getAmount();
                }
            }
        }

        double exempt13thMonth = Math.min(nonTaxable13thMonth, remainingNonTaxable13thMonth);
        taxable13thMonth += nonTaxable13thMonth - exempt13thMonth;
        nonTaxable13thMonth = exempt13thMonth;
        double taxableIncome = taxableSalaries + taxable13thMonth;

        double taxDue = round2(computeMonthlyWithholdingTax(taxableIncome));
        double taxWithheld = round2(payroll.getTaxAmount() == null ? 0.0 : payroll.getTaxAmount());
        double collectible = round2(taxDue - taxWithheld);

        return new PayrollAlphalistDTO(
                payroll.getEmployeeName(),
                taxIdNumber,
                round2(grossCompensation),
                round2(nonTaxable13thMonth),
                round2(nonTaxableSSSPhilHealth),
                round2(nonTaxableDeMinimis),
                round2(taxable13thMonth),
                round2(taxableSalaries),
                round2(taxableIncome),
                taxDue,
                taxWithheld,
                collectible
        );
    }

    public List<Payroll> getPayrollsByBatch(LocalDate paymentDate, String salaryType) {
        List<Payroll> payrolls = payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(paymentDate, salaryType);
        if (payrolls.isEmpty()) {
            throw new IllegalArgumentException("Payroll batch not found");
        }
        return payrolls;
    }

    @Transactional
    public void deletePayrollBatch(LocalDate paymentDate, String salaryType) {
        List<Payroll> payrolls = payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(paymentDate, salaryType);
        if (payrolls.isEmpty()) {
            throw new IllegalArgumentException("Payroll batch not found");
        }
        List<Long> payrollIds = payrolls.stream().map(Payroll::getId).toList();
        payrollLineItemRepository.deleteByPayrollIdIn(payrollIds);
        payrollRepository.deleteAll(payrolls);
    }

    private boolean matchesSummarySearch(PayrollSummaryDTO summary, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }
        String query = search.trim().toLowerCase();
        if (summary.getPaymentDate() != null && summary.getPaymentDate().toString().contains(query)) {
            return true;
        }
        if (summary.getSalaryType() != null && summary.getSalaryType().toLowerCase().contains(query)) {
            return true;
        }
        if (summary.getPayPeriodLabel() != null && summary.getPayPeriodLabel().toLowerCase().contains(query)) {
            return true;
        }
        if (summary.getStatus() != null && summary.getStatus().toLowerCase().contains(query)) {
            return true;
        }
        return false;
    }

    public Payroll getPayrollById(Long id) {
        return payrollRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Payroll not found"));
    }

    public Payroll updatePayroll(Long id, Payroll payload) {
        Payroll existing = payrollRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Payroll not found"));

        existing.setUserId(payload.getUserId());
        existing.setEmployeeNumber(payload.getEmployeeNumber());
        existing.setEmployeeName(payload.getEmployeeName());
        existing.setPosition(payload.getPosition());
        existing.setSalaryType(payload.getSalaryType());
        existing.setAmount(payload.getAmount());
        existing.setGrossPay(payload.getGrossPay());
        existing.setTaxAmount(payload.getTaxAmount());
        existing.setNetPay(payload.getNetPay());
        existing.setPaymentDate(payload.getPaymentDate());
        existing.setStatus(payload.getStatus());
        existing.setNotes(payload.getNotes());

        if (existing.getGrossPay() == null && existing.getAmount() != null) {
            existing.setGrossPay(existing.getAmount());
        }
        if (existing.getTaxAmount() == null) {
            existing.setTaxAmount(0.0);
        }
        if (existing.getNetPay() == null) {
            double gross = existing.getGrossPay() == null ? 0.0 : existing.getGrossPay();
            existing.setNetPay(gross - existing.getTaxAmount());
        }
        existing.setAmount(existing.getNetPay());

        return payrollRepository.save(existing);
    }

    public void deletePayroll(Long id) {
        if (!payrollRepository.existsById(id)) {
            throw new IllegalArgumentException("Payroll not found");
        }
        payrollRepository.deleteById(id);
    }

    public List<PayrollEmployeeDTO> getAllActiveEmployees() {
        List<User> users = userRepository.findByRoleInAndStatusIgnoreCase(PAYROLL_ELIGIBLE_ROLES, "ACTIVE");
        return users.stream()
                .filter(this::isPayrollEligible)
                .map(PayrollEmployeeDTO::new)
                .toList();
    }

    public PayrollEmployeeDTO updateEmployeeCompensation(Long userId, PayrollCompensationUpdateDTO request) {
        if (request.getBasicSalary() == null || request.getBasicSalary() < 0) {
            throw new IllegalArgumentException("Basic salary must be 0 or greater");
        }
        if (request.getAllowance() == null || request.getAllowance() < 0) {
            throw new IllegalArgumentException("Productivity incentive must be 0 or greater");
        }
        if (request.getSss() == null || request.getSss() < 0) {
            throw new IllegalArgumentException("SSS must be 0 or greater");
        }
        if (request.getPhilhealth() == null || request.getPhilhealth() < 0) {
            throw new IllegalArgumentException("PhilHealth must be 0 or greater");
        }
        if (request.getPagibig() == null || request.getPagibig() < 0) {
            throw new IllegalArgumentException("Pag-IBIG must be 0 or greater");
        }

        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        if (!PAYROLL_ELIGIBLE_ROLES.contains(user.getRole()) || !"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("Employee is not eligible for payroll");
        }

        user.setBasicSalary(round2(request.getBasicSalary()));
        user.setAllowance(round2(request.getAllowance()));
        user.setSss(round2(request.getSss()));
        user.setPhilhealth(round2(request.getPhilhealth()));
        user.setPagibig(round2(request.getPagibig()));

        User saved = userRepository.save(user);
        return new PayrollEmployeeDTO(saved);
    }

    public List<EmployeePayrollEntryDTO> getEmployeePayrollEntries(Long userId) {
        validateEligibleEmployee(userId);
        return employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(userId)
                .stream()
                .map(EmployeePayrollEntryDTO::new)
                .toList();
    }

    public EmployeePayrollEntryDTO addEmployeePayrollEntry(Long userId, EmployeePayrollEntryRequestDTO request) {
        validateEligibleEmployee(userId);
        validatePayrollEntryRequest(request);

        EmployeePayrollEntry entry = new EmployeePayrollEntry();
        entry.setUserId(userId);
        entry.setEntryName(request.getEntryName().trim());
        entry.setEntryType(request.getEntryType().trim().toUpperCase(Locale.ROOT));
        entry.setAmount(round2(request.getAmount()));
        entry.setAppliesToPeriod(normalizeAppliesToPeriod(request.getAppliesToPeriod()));
        entry.setActive(true);

        return new EmployeePayrollEntryDTO(employeePayrollEntryRepository.save(entry));
    }

    public EmployeePayrollEntryDTO updateEmployeePayrollEntry(Long userId, Long entryId, EmployeePayrollEntryRequestDTO request) {
        validateEligibleEmployee(userId);
        validatePayrollEntryRequest(request);

        EmployeePayrollEntry entry = employeePayrollEntryRepository.findByIdAndUserIdAndActiveTrue(entryId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Payroll entry not found"));

        entry.setEntryName(request.getEntryName().trim());
        entry.setEntryType(request.getEntryType().trim().toUpperCase(Locale.ROOT));
        entry.setAmount(round2(request.getAmount()));
        entry.setAppliesToPeriod(normalizeAppliesToPeriod(request.getAppliesToPeriod()));

        return new EmployeePayrollEntryDTO(employeePayrollEntryRepository.save(entry));
    }

    public void deleteEmployeePayrollEntry(Long userId, Long entryId) {
        validateEligibleEmployee(userId);
        EmployeePayrollEntry entry = employeePayrollEntryRepository.findByIdAndUserIdAndActiveTrue(entryId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Payroll entry not found"));
        entry.setActive(false);
        employeePayrollEntryRepository.save(entry);
    }

    // Statuses a payroll row moves through. A draft is computed and stored but is
    // withheld from employees; publishing releases it to their payslip view.
    public static final String PAYROLL_STATUS_DRAFT = "Draft";
    public static final String PAYROLL_STATUS_PUBLISHED = "Published";
    public static final String PAYROLL_STATUS_GENERATED = "Generated";

    @Transactional
    public PayrollDraftResultDTO generatePayrolls(PayrollGenerationRequestDTO request) {
        LocalDate paymentDate = request.getPaymentDate() == null ? LocalDate.now() : request.getPaymentDate();
        String salaryType = request.getSalaryType() == null || request.getSalaryType().isBlank() ? "Monthly" : request.getSalaryType();
        double periodFactor = resolveSalaryTypeFactor(salaryType);
        boolean isBiWeekly = isBiWeeklyType(salaryType);
        String payPeriodLabel = request.getPayPeriodLabel();
        Integer weekNumber = request.getWeekNumber();
        // Defaults to true: automatic late/substitution deduction and addition are
        // applied unless the system configuration explicitly turns them off.
        boolean autoPayrollDeduction = request.getAutoPayrollDeduction() == null || request.getAutoPayrollDeduction();
        String currentHalfPeriod = resolveHalfPeriod(paymentDate);
        Map<Long, Integer> lateMinutesByUser = isBiWeekly && "SECOND_HALF".equals(currentHalfPeriod)
                ? getLateMinutesForSecondHalf(paymentDate)
                : Collections.emptyMap();
        Map<Long, Integer> substitutionMinutesByUser = isBiWeekly && "SECOND_HALF".equals(currentHalfPeriod)
                ? getSubstitutionMinutesForSecondHalf(paymentDate)
                : Collections.emptyMap();

        List<User> users;
        if (request.getEmployeeIds() != null && !request.getEmployeeIds().isEmpty()) {
            users = userRepository.findByIdInAndRoleInAndStatusIgnoreCase(request.getEmployeeIds(), PAYROLL_ELIGIBLE_ROLES, "ACTIVE");
        } else {
            users = userRepository.findByRoleInAndStatusIgnoreCase(PAYROLL_ELIGIBLE_ROLES, "ACTIVE");
        }

        users = users.stream().filter(this::isPayrollEligible).toList();

        List<PayslipDTO> generatedPayslips = new ArrayList<>();

        // Employees whose compensation is incomplete are skipped rather than
        // aborting the run, so one incomplete record cannot stop every other
        // employee from being drafted. Each skip is reported back to the caller.
        List<String> skippedEmployees = new ArrayList<>();

        for (User user : users) {
            String employeeName = (user.getFirstName() + " " + user.getLastName()).trim();
            String employeeNumber = user.getEmployeeNumber();
            if (employeeNumber == null || employeeNumber.isBlank()) {
                employeeNumber = "EMP-" + user.getId();
            }

            if (user.getBasicSalary() == null) {
                skippedEmployees.add(employeeName + " - basic salary is not set");
                continue;
            }
            if (user.getAllowance() == null) {
                skippedEmployees.add(employeeName + " - productivity incentive is not set");
                continue;
            }

            double monthlySalary = round2(user.getBasicSalary());
            double monthlyAllowance = round2(user.getAllowance());
            double employeeSalary = round2(monthlySalary * periodFactor);
            double employeeAllowance = round2(monthlyAllowance * periodFactor);
            double sss = round2(user.getSss() == null ? 0.0 : user.getSss());
            double philhealth = round2(user.getPhilhealth() == null ? 0.0 : user.getPhilhealth());
            double pagibig = round2(user.getPagibig() == null ? 0.0 : user.getPagibig());

                List<EmployeePayrollEntry> additionalEntries = loadActiveEntries(user.getId());
                List<EmployeePayrollEntry> applicableEntries = additionalEntries.stream()
                    .filter(entry -> appliesToCurrentHalf(entry, currentHalfPeriod))
                    .toList();

                double extraCreditTotal = applicableEntries.stream()
                    .filter(entry -> "CREDIT".equalsIgnoreCase(entry.getEntryType()))
                    .filter(entry -> !isSubstitutionCreditEntry(entry))
                    .map(EmployeePayrollEntry::getAmount)
                    .filter(Objects::nonNull)
                    .reduce(0.0, Double::sum);
                int substitutionMinutes = substitutionMinutesByUser.getOrDefault(user.getId(), 0);
                double substitutionCredit = 0.0;
                if (autoPayrollDeduction) {
                    substitutionCredit = round2((substitutionMinutes / 22.0 / 8.0 / 60.0) * monthlySalary);
                }
                extraCreditTotal += substitutionCredit;
                // Loan deductions require both an active loan and a matching manual
                // loan DEBIT entry. The configured entry caps the deduction and is
                // folded into the corresponding payslip line.
                // Loan balances and PAYMENT receipt rows are committed only when
                // this payroll draft is published; drafting must leave loan records
                // unchanged.
            double manualScaLoanDebit = manualLoanDebitFor(applicableEntries, ENTRY_NAME_SCA_LOAN);
            Map<String, Double> manualSssLoanDebits = sssLoanEntryNames().stream()
                    .collect(Collectors.toMap(
                            Function.identity(),
                            entryName -> manualLoanDebitFor(applicableEntries, entryName),
                            (first, second) -> first,
                            LinkedHashMap::new));
            double manualPeraaLoanDebit = manualLoanDebitFor(applicableEntries, ENTRY_NAME_PERAA_LOAN);
            Map<String, Double> manualPagibigLoanDebits = pagibigLoanEntryNames().stream()
                    .collect(Collectors.toMap(
                            Function.identity(),
                            entryName -> manualLoanDebitFor(applicableEntries, entryName),
                            (first, second) -> first,
                            LinkedHashMap::new));
            double extraDebitTotal = applicableEntries.stream()
                    .filter(entry -> "DEBIT".equalsIgnoreCase(entry.getEntryType()))
                .filter(entry -> !isLoanProgramDebit(entry) && !isLateDeductionEntry(entry))
                    .map(EmployeePayrollEntry::getAmount)
                    .filter(Objects::nonNull)
                    .reduce(0.0, Double::sum);

            int lateMinutes = lateMinutesByUser.getOrDefault(user.getId(), 0);
            double lateDeduction = 0.0;
            if (autoPayrollDeduction) {
                lateDeduction = round2((lateMinutes / 22.0 / 8.0 / 60.0) * monthlySalary);
            }
            extraDebitTotal += lateDeduction;

            double grossPay = employeeSalary + employeeAllowance + extraCreditTotal;

            double contributionDeduction = 0.0;
            double withholdingTax = 0.0;

            if (isBiWeekly) {
                if ("FIRST_HALF".equals(currentHalfPeriod)) {
                    contributionDeduction = sss + philhealth;
                    withholdingTax = 0.0;
                } else {
                    contributionDeduction = pagibig;
                    double monthlyTaxableIncome = Math.max(0.0, (monthlySalary + monthlyAllowance) - (sss + philhealth + pagibig));
                    withholdingTax = computeMonthlyWithholdingTax(monthlyTaxableIncome);
                }
            } else {
                contributionDeduction = sss + philhealth + pagibig;
                double taxableIncome = Math.max(0.0, grossPay - contributionDeduction);
                withholdingTax = computeMonthlyWithholdingTax(taxableIncome);
            }

            // Process only active loans with an applicable manual loan DEBIT entry.
            // Newest loans are applied first, bounded by the entry amount, balance,
            // and net pay available after other deductions.
            double scaLoanDeduction = 0.0;
            Map<String, Double> sssLoanDeductions = sssLoanEntryNames().stream()
                    .collect(Collectors.toMap(
                            Function.identity(), entryName -> 0.0, (first, second) -> first, LinkedHashMap::new));
            double peraaLoanDeduction = 0.0;
            Map<String, Double> pagibigLoanDeductions = pagibigLoanEntryNames().stream()
                    .collect(Collectors.toMap(
                            Function.identity(), entryName -> 0.0, (first, second) -> first, LinkedHashMap::new));
            double availableForLoanDeduction = grossPay - extraDebitTotal - contributionDeduction - withholdingTax;
            List<Loan> activeLoans = new ArrayList<>(loanRepository.findByEmployeeId(user.getId()));
            log.debug("Employee {} (userId={}): found {} loans, availableForLoanDeduction={}", employeeName, user.getId(), activeLoans.size(), availableForLoanDeduction);
            activeLoans.sort((a, b) -> (b.getCreatedAt() != null ? b.getCreatedAt() : LocalDateTime.MIN)
                    .compareTo(a.getCreatedAt() != null ? a.getCreatedAt() : LocalDateTime.MIN));
            for (Loan loan : activeLoans) {
                String loanStatus = loan.getStatus() != null ? loan.getStatus().toUpperCase() : "PENDING";
                if (!("PENDING".equals(loanStatus) || "APPROVED".equals(loanStatus))) continue;
                Double remaining = loan.getRemainingBalance();
                if (remaining == null || remaining <= 0.0) continue;
                if (availableForLoanDeduction <= 0.0) break;
                double configuredLoanDebit;
                if (isSssLoan(loan)) {
                    configuredLoanDebit = manualSssLoanDebits.getOrDefault(sssLoanEntryName(loan), 0.0)
                            - sssLoanDeductions.getOrDefault(sssLoanEntryName(loan), 0.0);
                } else if (isPeraaLoan(loan)) {
                    configuredLoanDebit = manualPeraaLoanDebit - peraaLoanDeduction;
                } else if (isPagibigLoan(loan)) {
                    configuredLoanDebit = manualPagibigLoanDebits.getOrDefault(pagibigLoanEntryName(loan), 0.0)
                            - pagibigLoanDeductions.getOrDefault(pagibigLoanEntryName(loan), 0.0);
                } else {
                    configuredLoanDebit = manualScaLoanDebit - scaLoanDeduction;
                }
                if (configuredLoanDebit <= 0.0) continue;

                double deduction = Math.min(remaining, availableForLoanDeduction);
                deduction = Math.min(deduction, configuredLoanDebit);
                if (deduction <= 0.0) continue;

                log.debug("  Loan id={}: status={}, remaining={}, deducting={}", loan.getId(), loan.getStatus(), remaining, deduction);
                if (isSssLoan(loan)) {
                    sssLoanDeductions.merge(sssLoanEntryName(loan), deduction, Double::sum);
                } else if (isPeraaLoan(loan)) {
                    peraaLoanDeduction += deduction;
                } else if (isPagibigLoan(loan)) {
                    pagibigLoanDeductions.merge(pagibigLoanEntryName(loan), deduction, Double::sum);
                } else {
                    scaLoanDeduction += deduction;
                }
                availableForLoanDeduction -= deduction;
            }
            double totalScaLoanDebit = scaLoanDeduction;
            double totalSssLoanDebit = sssLoanDeductions.values().stream().mapToDouble(Double::doubleValue).sum();
            double totalPeraaLoanDebit = peraaLoanDeduction;
            double totalPagibigLoanDebit = pagibigLoanDeductions.values().stream().mapToDouble(Double::doubleValue).sum();
            extraDebitTotal += totalScaLoanDebit + totalSssLoanDebit + totalPeraaLoanDebit + totalPagibigLoanDebit;

                double netPay = grossPay - contributionDeduction - withholdingTax - extraDebitTotal;

            Payroll payroll = new Payroll();
            payroll.setUserId(user.getId());
            payroll.setEmployeeNumber(employeeNumber);
            payroll.setEmployeeName(employeeName);
            payroll.setPosition(user.getRole().name());
            payroll.setSalaryType(salaryType);
            payroll.setPaymentDate(paymentDate);
            // Stored as a draft. Employees cannot see it until the batch is
            // published, so the figures can be reviewed first.
            payroll.setStatus(PAYROLL_STATUS_DRAFT);
            // Notes carry the pay period label only. Whether the run is a draft or
            // published is already recorded in status, so a "draft" prefix here would
            // only leak into the Pay Period display on the batch summary.
            String note;
            if (payPeriodLabel != null && !payPeriodLabel.isBlank()) {
                note = payPeriodLabel.trim();
            } else if (weekNumber != null) {
                note = "Week " + weekNumber;
            } else {
                note = "";
            }
            payroll.setNotes(note);
            payroll.setGrossPay(round2(grossPay));
            payroll.setTaxAmount(round2(withholdingTax));
            payroll.setNetPay(round2(netPay));
            payroll.setAmount(payroll.getNetPay());

            Payroll savedPayroll = payrollRepository.save(payroll);

                List<PayrollLineItem> items = new ArrayList<>();
                items.add(lineItem(savedPayroll.getId(), "Basic Salary", "CREDIT", round2(employeeSalary)));
                items.add(lineItem(savedPayroll.getId(), "Productivity Incentive", "CREDIT", round2(employeeAllowance)));
                for (EmployeePayrollEntry extraEntry : applicableEntries) {
                // A manual program debit ("SCA Loan"/"SSS Loan") is folded into that
                // program's single consolidated line below, so skip the raw manual
                // row here to avoid showing (and implying) the same debit twice.
                if (isLoanProgramDebit(extraEntry)) {
                    continue;
                }
                if (isLateDeductionEntry(extraEntry)) {
                    continue;
                }
                if (isSubstitutionCreditEntry(extraEntry)) {
                    continue;
                }
                items.add(lineItem(
                    savedPayroll.getId(),
                    extraEntry.getEntryName(),
                    extraEntry.getEntryType(),
                    round2(extraEntry.getAmount() == null ? 0.0 : extraEntry.getAmount())
                ));
                }
                if (isBiWeekly) {
                    if ("FIRST_HALF".equals(currentHalfPeriod)) {
                        items.add(lineItem(savedPayroll.getId(), "SSS", "DEBIT", round2(sss)));
                        items.add(lineItem(savedPayroll.getId(), "PhilHealth", "DEBIT", round2(philhealth)));
                    } else {
                        items.add(lineItem(savedPayroll.getId(), "Pag-IBIG", "DEBIT", round2(pagibig)));
                    }
                } else {
                    items.add(lineItem(savedPayroll.getId(), "SSS", "DEBIT", round2(sss)));
                    items.add(lineItem(savedPayroll.getId(), "PhilHealth", "DEBIT", round2(philhealth)));
                    items.add(lineItem(savedPayroll.getId(), "Pag-IBIG", "DEBIT", round2(pagibig)));
                }
                items.add(lineItem(savedPayroll.getId(), "Withholding Tax", "DEBIT", round2(withholdingTax)));
                if (lateDeduction > 0.0) {
                    items.add(lineItem(savedPayroll.getId(), "Late Deduction", "DEBIT", lateDeduction));
                }
                if (substitutionCredit > 0.0) {
                    items.add(lineItem(savedPayroll.getId(), "Substitution Credit", "CREDIT", substitutionCredit));
                }

                // SCA Loan line item — one consolidated entry for all SCA loan
                // deductions applied to this payroll run.
                if (totalScaLoanDebit > 0.0) {
                    items.add(lineItem(savedPayroll.getId(), "SCA Loan", "DEBIT", round2(totalScaLoanDebit)));
                }

                for (String entryName : sssLoanEntryNames()) {
                    double amount = sssLoanDeductions.getOrDefault(entryName, 0.0);
                    if (amount > 0.0) {
                        items.add(lineItem(savedPayroll.getId(), entryName, "DEBIT", round2(amount)));
                    }
                }

                // Peraa Loan line item — one consolidated entry for all PERAA loan
                // deductions applied to this payroll run.
                if (totalPeraaLoanDebit > 0.0) {
                    items.add(lineItem(savedPayroll.getId(), "Peraa Loan", "DEBIT", round2(totalPeraaLoanDebit)));
                }

                for (String entryName : pagibigLoanEntryNames()) {
                    double amount = pagibigLoanDeductions.getOrDefault(entryName, 0.0);
                    if (amount > 0.0) {
                        items.add(lineItem(savedPayroll.getId(), entryName, "DEBIT", round2(amount)));
                    }
                }

            payrollLineItemRepository.saveAll(items);

            List<PayrollLineItemDTO> lineItemDTOs = items.stream().map(PayrollLineItemDTO::new).toList();
            generatedPayslips.add(new PayslipDTO(savedPayroll, lineItemDTOs));
        }

        return new PayrollDraftResultDTO(generatedPayslips, skippedEmployees);
    }

    // Releases the drafts for a payment date and salary type by moving them to
    // PUBLISHED, which is what makes them visible to employees.
    //
    // When force is false the stored net pay is compared against a fresh in-memory
    // recalculation. A mismatch means a salary, allowance or adjustment changed
    // after the draft was made, so the figures that were reviewed no longer match
    // what would be released. The publish is then refused and the affected
    // employees are named, so you can re-draft deliberately instead of releasing
    // stale numbers. Passing force releases the drafts as they stand.
    @Transactional
    public Map<String, Object> publishPayrollBatch(
            LocalDate paymentDate,
            String salaryType,
            boolean force) {

        List<Payroll> batch = payrollRepository
                .findByPaymentDateAndSalaryTypeOrderByIdDesc(paymentDate, salaryType);

        List<Payroll> pending = batch.stream()
                .filter(p -> PAYROLL_STATUS_DRAFT.equals(p.getStatus()))
                .toList();

        int alreadyProcessed = batch.size() - pending.size();
        List<String> drifted = force ? List.of() : findDriftedPayslips(pending);

        int published = 0;
        if (drifted.isEmpty() && !pending.isEmpty()) {
            LocalDateTime releasedAt = LocalDateTime.now();
            for (Payroll payroll : pending) {
                applyPublishedLoanDeductions(payroll, releasedAt);
                payroll.setStatus(PAYROLL_STATUS_PUBLISHED);
                payroll.setPublishedAt(releasedAt);
                published++;
            }
            payrollRepository.saveAll(pending);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("drafts", pending.size());
        result.put("published", published);
        result.put("driftedEmployees", drifted);
        result.put("skippedAlreadyProcessed", alreadyProcessed);
        result.put("requiresForce", !drifted.isEmpty());
        return result;
    }

    // Loan payments are posted only when the associated payroll is released.
    // Draft line items hold the reviewed program totals; those totals are then
    // allocated against the employee's current active loans at publish time.
    private void applyPublishedLoanDeductions(Payroll payroll, LocalDateTime publishedAt) {
        if (payroll.getUserId() == null) {
            return;
        }

        Map<String, Double> remainingDeductions = new LinkedHashMap<>();
        remainingDeductions.put(LOAN_TYPE_SCA, 0.0);
        sssLoanEntryNames().forEach(entryName -> remainingDeductions.put(entryName, 0.0));
        remainingDeductions.put(LOAN_TYPE_PERAA, 0.0);
        pagibigLoanEntryNames().forEach(entryName -> remainingDeductions.put(entryName, 0.0));

        for (PayrollLineItem item : payrollLineItemRepository.findByPayrollIdOrderByIdAsc(payroll.getId())) {
            if (!"DEBIT".equalsIgnoreCase(item.getEntryType()) || item.getAmount() == null) {
                continue;
            }
            String itemName = item.getItemName();
            String loanType = isSssLoanEntryName(itemName) ? LOAN_TYPE_SSS
                    : isPagibigLoanEntryName(itemName) ? LOAN_TYPE_PAGIBIG
                    : isLoanProgramEntryName(itemName, ENTRY_NAME_PERAA_LOAN) ? LOAN_TYPE_PERAA
                    : isLoanProgramEntryName(itemName, ENTRY_NAME_SCA_LOAN) ? LOAN_TYPE_SCA : null;
            if (loanType != null) {
                String deductionKey = LOAN_TYPE_SSS.equals(loanType) ? normalizeSssLoanEntryName(itemName)
                        : LOAN_TYPE_PAGIBIG.equals(loanType) ? normalizePagibigLoanEntryName(itemName) : loanType;
                remainingDeductions.compute(
                        deductionKey, (key, amount) -> amount + Math.max(0.0, item.getAmount()));
            }
        }

        List<Loan> activeLoans = new ArrayList<>(loanRepository.findByEmployeeId(payroll.getUserId()));
        activeLoans.sort((a, b) -> (b.getCreatedAt() != null ? b.getCreatedAt() : LocalDateTime.MIN)
                .compareTo(a.getCreatedAt() != null ? a.getCreatedAt() : LocalDateTime.MIN));

        List<Loan> updatedLoans = new ArrayList<>();
        List<Loan> paymentRecords = new ArrayList<>();
        for (Loan loan : activeLoans) {
            String status = loan.getStatus() == null ? "PENDING" : loan.getStatus().toUpperCase(Locale.ROOT);
            if (!("PENDING".equals(status) || "APPROVED".equals(status))) {
                continue;
            }

            boolean sssLoan = isSssLoan(loan);
            String loanType = sssLoan ? LOAN_TYPE_SSS
                    : isPeraaLoan(loan) ? LOAN_TYPE_PERAA
                    : isPagibigLoan(loan) ? LOAN_TYPE_PAGIBIG : LOAN_TYPE_SCA;
            String deductionKey = sssLoan ? sssLoanEntryName(loan)
                    : isPagibigLoan(loan) ? pagibigLoanEntryName(loan) : loanType;
            double remainingProgramDeduction = remainingDeductions.getOrDefault(deductionKey, 0.0);
            double balance = loan.getRemainingBalance() == null ? 0.0 : loan.getRemainingBalance();
            if (remainingProgramDeduction <= 0.0 || balance <= 0.0) {
                continue;
            }

            double deduction = round2(Math.min(balance, remainingProgramDeduction));
            if (deduction <= 0.0) {
                continue;
            }

            double amountPaid = round2((loan.getAmountPaid() == null ? 0.0 : loan.getAmountPaid()) + deduction);
            double newBalance = round2(Math.max(0.0,
                    (loan.getLoanAmount() == null ? balance : loan.getLoanAmount()) - amountPaid));
            loan.setAmountPaid(amountPaid);
            loan.setRemainingBalance(newBalance);
            loan.setUpdatedAt(publishedAt);
            if (newBalance <= 0.01) {
                loan.setStatus("PAID");
            }
            updatedLoans.add(loan);
            remainingDeductions.put(deductionKey, round2(remainingProgramDeduction - deduction));

            Loan paymentRecord = new Loan();
            paymentRecord.setEmployeeId(loan.getEmployeeId());
            paymentRecord.setEmployeeName(loan.getEmployeeName());
            paymentRecord.setEmployeeNumber(loan.getEmployeeNumber());
            paymentRecord.setLoanAmount(loan.getLoanAmount());
            paymentRecord.setAmountPaid(deduction);
            paymentRecord.setRemainingBalance(newBalance);
            paymentRecord.setInterestRate(loan.getInterestRate());
            paymentRecord.setStartDate(payroll.getPaymentDate());
            paymentRecord.setDueDate(loan.getDueDate());
            paymentRecord.setReason(loan.getReason());
            paymentRecord.setLoanType(loanType);
            paymentRecord.setLoanCategory(loan.getLoanCategory());
            paymentRecord.setStatus("PAYMENT");
            paymentRecord.setCreatedAt(publishedAt);
            paymentRecord.setUpdatedAt(publishedAt);
            paymentRecords.add(paymentRecord);
        }

        if (!updatedLoans.isEmpty()) {
            loanRepository.saveAll(updatedLoans);
        }
        if (!paymentRecords.isEmpty()) {
            loanRepository.saveAll(paymentRecords);
        }
    }

    // Drafted runs that have not been released yet. Publishing is deliberately
    // driven from this list rather than only from the create action, so a draft can
    // be reviewed and released at any later time.
    public List<PayrollDraftBatchDTO> getPendingDraftBatches() {
        return payrollRepository.findPendingDraftBatches().stream()
                .map(b -> new PayrollDraftBatchDTO(
                        b.getPaymentDate(),
                        b.getSalaryType(),
                        b.getDraftCount(),
                        b.getTotalNetPay()))
                .toList();
    }

    // Recomputes each draft's net pay in memory and reports the ones that no longer
    // match what is stored. Nothing is written, so a refused publish leaves the
    // drafts exactly as they were.
    private List<String> findDriftedPayslips(List<Payroll> drafts) {
        List<String> drifted = new ArrayList<>();
        for (Payroll draft : drafts) {
            if (draft.getUserId() == null) {
                continue;
            }
            try {
                User user = userRepository.findById(draft.getUserId()).orElse(null);
                if (user == null || !isPayrollEligible(user)) {
                    drifted.add(draft.getEmployeeName());
                    continue;
                }
                double expectedNet = recalculateNetPay(user, draft);
                Double storedNet = draft.getNetPay();
                if (storedNet == null || Math.abs(round2(storedNet) - round2(expectedNet)) > 0.009) {
                    drifted.add(draft.getEmployeeName());
                }
            } catch (RuntimeException ex) {
                // Compensation is incomplete now, so the draft cannot be reproduced.
                // Treat it as drifted rather than releasing a figure we cannot verify.
                drifted.add(draft.getEmployeeName());
            }
        }
        return drifted;
    }

    // Recomputes net pay for one employee against a stored payroll row, using the
    // same components the original run used.
    private double recalculateNetPay(User user, Payroll draft) {
        double periodFactor = resolveSalaryTypeFactor(draft.getSalaryType());
        boolean isBiWeekly = isBiWeeklyType(draft.getSalaryType());

        double monthlySalary = round2(user.getBasicSalary());
        double monthlyAllowance = round2(user.getAllowance());
        double employeeSalary = round2(monthlySalary * periodFactor);
        double employeeAllowance = round2(monthlyAllowance * periodFactor);
        double sss = round2(user.getSss() == null ? 0.0 : user.getSss());
        double philhealth = round2(user.getPhilhealth() == null ? 0.0 : user.getPhilhealth());
        double pagibig = round2(user.getPagibig() == null ? 0.0 : user.getPagibig());

        String currentHalfPeriod = draft.getPaymentDate() == null
                ? null
                : resolveHalfPeriod(draft.getPaymentDate());
        List<EmployeePayrollEntry> applicable = loadActiveEntries(user.getId()).stream()
                .filter(entry -> appliesToCurrentHalf(entry, currentHalfPeriod))
                .toList();

        double extraCreditTotal = applicable.stream()
                .filter(entry -> "CREDIT".equalsIgnoreCase(entry.getEntryType()))
                .filter(entry -> !isSubstitutionCreditEntry(entry))
                .map(EmployeePayrollEntry::getAmount)
                .filter(Objects::nonNull)
                .reduce(0.0, Double::sum);
        double extraDebitTotal = applicable.stream()
                .filter(entry -> "DEBIT".equalsIgnoreCase(entry.getEntryType()))
                .filter(entry -> !isLoanProgramDebit(entry) && !isLateDeductionEntry(entry))
                .map(EmployeePayrollEntry::getAmount)
                .filter(Objects::nonNull)
                .reduce(0.0, Double::sum);
        double manualScaLoanDebit = applicable.stream()
                .filter(entry -> "DEBIT".equalsIgnoreCase(entry.getEntryType()))
                .filter(entry -> entry.getEntryName() != null
                        && "SCA LOAN".equals(entry.getEntryName().trim().toUpperCase(Locale.ROOT)))
                .map(EmployeePayrollEntry::getAmount)
                .filter(Objects::nonNull)
                .reduce(0.0, Double::sum);
        Map<String, Double> manualSssLoanDebits = sssLoanEntryNames().stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        entryName -> applicable.stream()
                                .filter(entry -> "DEBIT".equalsIgnoreCase(entry.getEntryType()))
                                .filter(entry -> isLoanProgramEntryName(entry.getEntryName(), entryName))
                                .map(EmployeePayrollEntry::getAmount)
                                .filter(Objects::nonNull)
                                .reduce(0.0, Double::sum),
                        (first, second) -> first,
                        LinkedHashMap::new));
        double manualPeraaLoanDebit = applicable.stream()
                .filter(entry -> "DEBIT".equalsIgnoreCase(entry.getEntryType()))
                .filter(entry -> entry.getEntryName() != null
                        && "PERAA LOAN".equals(entry.getEntryName().trim().toUpperCase(Locale.ROOT)))
                .map(EmployeePayrollEntry::getAmount)
                .filter(Objects::nonNull)
                .reduce(0.0, Double::sum);
        Map<String, Double> manualPagibigLoanDebits = pagibigLoanEntryNames().stream()
            .collect(Collectors.toMap(
                    Function.identity(),
                    entryName -> applicable.stream()
                            .filter(entry -> "DEBIT".equalsIgnoreCase(entry.getEntryType()))
                            .filter(entry -> isLoanProgramEntryName(entry.getEntryName(), entryName))
                            .map(EmployeePayrollEntry::getAmount)
                            .filter(Objects::nonNull)
                            .reduce(0.0, Double::sum),
                    (first, second) -> first,
                    LinkedHashMap::new));

        double grossPay = employeeSalary + employeeAllowance + extraCreditTotal;
        if (isBiWeekly && "SECOND_HALF".equals(currentHalfPeriod)) {
            int substitutionMinutes = getSubstitutionMinutesForSecondHalf(draft.getPaymentDate())
                    .getOrDefault(user.getId(), 0);
            grossPay += round2((substitutionMinutes / 22.0 / 8.0 / 60.0) * monthlySalary);
            int lateMinutes = getLateMinutesForSecondHalf(draft.getPaymentDate())
                    .getOrDefault(user.getId(), 0);
            extraDebitTotal += round2((lateMinutes / 22.0 / 8.0 / 60.0) * monthlySalary);
        }
        double contributionDeduction;
        double withholdingTax;

        if (isBiWeekly) {
            if ("FIRST_HALF".equals(currentHalfPeriod)) {
                contributionDeduction = sss + philhealth;
                withholdingTax = 0.0;
            } else {
                contributionDeduction = pagibig;
                double monthlyTaxableIncome = Math.max(0.0, (monthlySalary + monthlyAllowance) - (sss + philhealth + pagibig));
                withholdingTax = computeMonthlyWithholdingTax(monthlyTaxableIncome);
            }
        } else {
            contributionDeduction = sss + philhealth + pagibig;
            withholdingTax = computeMonthlyWithholdingTax(Math.max(0.0, grossPay - contributionDeduction));
        }

        double availableForLoanDeduction = grossPay - extraDebitTotal - contributionDeduction - withholdingTax;
        List<Loan> activeLoans = new ArrayList<>(loanRepository.findByEmployeeId(user.getId()));
        activeLoans.sort((a, b) -> (b.getCreatedAt() != null ? b.getCreatedAt() : LocalDateTime.MIN)
                .compareTo(a.getCreatedAt() != null ? a.getCreatedAt() : LocalDateTime.MIN));
        double scaLoanDeduction = 0.0;
        Map<String, Double> sssLoanDeductions = sssLoanEntryNames().stream()
                .collect(Collectors.toMap(
                        Function.identity(), entryName -> 0.0, (first, second) -> first, LinkedHashMap::new));
        double peraaLoanDeduction = 0.0;
        Map<String, Double> pagibigLoanDeductions = pagibigLoanEntryNames().stream()
                .collect(Collectors.toMap(
                        Function.identity(), entryName -> 0.0, (first, second) -> first, LinkedHashMap::new));
        for (Loan loan : activeLoans) {
            String loanStatus = loan.getStatus() != null ? loan.getStatus().toUpperCase() : "PENDING";
            if (!("PENDING".equals(loanStatus) || "APPROVED".equals(loanStatus))) continue;
            Double remaining = loan.getRemainingBalance();
            if (remaining == null || remaining <= 0.0) continue;
            if (availableForLoanDeduction <= 0.0) break;
            boolean sssRow = isSssLoan(loan);
            boolean peraaRow = isPeraaLoan(loan);
            boolean pagibigRow = isPagibigLoan(loan);
            String sssEntryName = sssRow ? sssLoanEntryName(loan) : null;
            String pagibigEntryName = pagibigRow ? pagibigLoanEntryName(loan) : null;
            double configuredLoanDebit;
            if (sssRow) {
                configuredLoanDebit = manualSssLoanDebits.getOrDefault(sssEntryName, 0.0)
                        - sssLoanDeductions.getOrDefault(sssEntryName, 0.0);
            } else if (peraaRow) {
                configuredLoanDebit = manualPeraaLoanDebit - peraaLoanDeduction;
            } else if (pagibigRow) {
                configuredLoanDebit = manualPagibigLoanDebits.getOrDefault(pagibigEntryName, 0.0)
                        - pagibigLoanDeductions.getOrDefault(pagibigEntryName, 0.0);
            } else {
                configuredLoanDebit = manualScaLoanDebit - scaLoanDeduction;
            }
            if (configuredLoanDebit <= 0.0) continue;

            double deduction = Math.min(Math.min(remaining, availableForLoanDeduction), configuredLoanDebit);
            if (deduction <= 0.0) continue;

            if (sssRow) {
                sssLoanDeductions.merge(sssEntryName, deduction, Double::sum);
            } else if (peraaRow) {
                peraaLoanDeduction += deduction;
            } else if (pagibigRow) {
                pagibigLoanDeductions.merge(pagibigEntryName, deduction, Double::sum);
            } else {
                scaLoanDeduction += deduction;
            }
            availableForLoanDeduction -= deduction;
        }

        double totalSssLoanDebit = sssLoanDeductions.values().stream().mapToDouble(Double::doubleValue).sum();
        double totalPagibigLoanDebit = pagibigLoanDeductions.values().stream().mapToDouble(Double::doubleValue).sum();

        return grossPay - contributionDeduction - withholdingTax - extraDebitTotal
                - scaLoanDeduction - totalSssLoanDebit - peraaLoanDeduction - totalPagibigLoanDebit;
    }

    public PayslipDTO getPayslip(Long payrollId) {
        Payroll payroll = payrollRepository.findById(payrollId).orElseThrow(() -> new IllegalArgumentException("Payroll not found"));
        List<PayrollLineItemDTO> lineItems = payrollLineItemRepository.findByPayrollIdOrderByIdAsc(payrollId)
                .stream()
                .map(PayrollLineItemDTO::new)
                .toList();
        return new PayslipDTO(payroll, lineItems);
    }

    public List<PayslipDTO> getPayslipsForUser(Long userId) {
        List<Payroll> payrolls = payrollRepository.findByUserIdOrderByIdDesc(userId);
        if (payrolls == null) {
            return Collections.emptyList();
        }
        return payrolls.stream()
                .filter(this::isVisibleToEmployee)
                .map(p -> getPayslip(p.getId()))
                .toList();
    }

    // Used by payroll administrators (ADMIN/ACCOUNTANT/FINANCE) to open any
    // employee's payslips from payslip.html?employeeNumber=... The same draft
    // filter applies so admins see exactly what the employee would see.
    public List<PayslipDTO> getPayslipsForEmployee(String employeeNumber) {
        List<Payroll> payrolls = payrollRepository.findByEmployeeNumberOrderByIdDesc(employeeNumber);
        if (payrolls == null) {
            return Collections.emptyList();
        }
        return payrolls.stream()
                .filter(this::isVisibleToEmployee)
                .map(p -> getPayslip(p.getId()))
                .toList();
    }

    // Drafts are withheld from the employee payslip view. Rows created before the
    // split carry the older "Generated" status, which stays visible so historic
    // payslips do not disappear.
    private boolean isVisibleToEmployee(Payroll payroll) {
        return !PAYROLL_STATUS_DRAFT.equals(payroll.getStatus());
    }

    protected double computeMonthlyWithholdingTax(double taxableMonthlyIncome) {
        if (taxableMonthlyIncome <= 20833.0) {
            return 0.0;
        }
        if (taxableMonthlyIncome <= 33333.0) {
            return (taxableMonthlyIncome - 20833.0) * 0.15;
        }
        if (taxableMonthlyIncome <= 66667.0) {
            return 1875.0 + ((taxableMonthlyIncome - 33333.0) * 0.20);
        }
        if (taxableMonthlyIncome <= 166667.0) {
            return 8541.80 + ((taxableMonthlyIncome - 66667.0) * 0.25);
        }
        if (taxableMonthlyIncome <= 666667.0) {
            return 33541.80 + ((taxableMonthlyIncome - 166667.0) * 0.30);
        }
        return 183541.80 + ((taxableMonthlyIncome - 666667.0) * 0.35);
    }

    private PayrollLineItem lineItem(Long payrollId, String itemName, String entryType, Double amount) {
        PayrollLineItem item = new PayrollLineItem();
        item.setPayrollId(payrollId);
        item.setItemName(itemName);
        item.setEntryType(entryType.toUpperCase(Locale.ROOT));
        item.setAmount(amount);
        return item;
    }

    private void validateEligibleEmployee(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        if (!isPayrollEligible(user)) {
            throw new IllegalArgumentException("Employee is not eligible for payroll");
        }
    }

    private boolean isPayrollEligible(User user) {
        return PAYROLL_ELIGIBLE_ROLES.contains(user.getRole())
                && "ACTIVE".equalsIgnoreCase(user.getStatus())
                && Boolean.TRUE.equals(user.getIsEmployee());
    }

    private double resolveSalaryTypeFactor(String salaryType) {
        if (salaryType == null) {
            return 1.0;
        }
        String normalized = salaryType.trim().toUpperCase(Locale.ROOT);
        if ("BI-WEEKLY".equals(normalized) || "BIWEEKLY".equals(normalized)) {
            return 0.5;
        }
        if ("WEEKLY".equals(normalized)) {
            return 0.25;
        }
        return 1.0;
    }

    private boolean isBiWeeklyType(String salaryType) {
        if (salaryType == null) {
            return false;
        }
        String normalized = salaryType.trim().toUpperCase(Locale.ROOT);
        return "BI-WEEKLY".equals(normalized) || "BIWEEKLY".equals(normalized);
    }

    private void validatePayrollEntryRequest(EmployeePayrollEntryRequestDTO request) {
        if (request.getEntryName() == null || request.getEntryName().isBlank()) {
            throw new IllegalArgumentException("Entry name is required");
        }
        if (request.getAmount() == null || request.getAmount() < 0) {
            throw new IllegalArgumentException("Amount must be 0 or greater");
        }
        String type = request.getEntryType() == null ? "" : request.getEntryType().trim().toUpperCase(Locale.ROOT);
        if (!"CREDIT".equals(type) && !"DEBIT".equals(type)) {
            throw new IllegalArgumentException("Entry type must be CREDIT or DEBIT");
        }

        normalizeAppliesToPeriod(request.getAppliesToPeriod());
    }

    // Sums the active manual DEBIT rows addressed to one loan deduction line.
    private double manualLoanDebitFor(List<EmployeePayrollEntry> entries, String programEntryName) {
        return entries.stream()
                .filter(entry -> "DEBIT".equalsIgnoreCase(entry.getEntryType()))
                .filter(entry -> isLoanProgramEntryName(entry.getEntryName(), programEntryName))
                .map(EmployeePayrollEntry::getAmount)
                .filter(Objects::nonNull)
                .reduce(0.0, Double::sum);
    }

    // True when the row is a DEBIT addressed to any auto-deducted loan program.
    // Such rows are folded into their program's consolidated payslip line
    // instead of being listed separately.
    private boolean isLoanProgramDebit(EmployeePayrollEntry entry) {
        return "DEBIT".equalsIgnoreCase(entry.getEntryType())
                && (isLoanProgramEntryName(entry.getEntryName(), ENTRY_NAME_SCA_LOAN)
                        || isSssLoanEntryName(entry.getEntryName())
                        || isPagibigLoanEntryName(entry.getEntryName())
                        || isLoanProgramEntryName(entry.getEntryName(), ENTRY_NAME_PERAA_LOAN)
                        );
    }

    private boolean isLateDeductionEntry(EmployeePayrollEntry entry) {
        return entry.getEntryName() != null
                && "LATE DEDUCTION".equals(entry.getEntryName().trim().toUpperCase(Locale.ROOT));
    }

    private boolean isSubstitutionCreditEntry(EmployeePayrollEntry entry) {
        return "CREDIT".equalsIgnoreCase(entry.getEntryType())
                && entry.getEntryName() != null
                && "SUBSTITUTION CREDIT".equals(entry.getEntryName().trim().toUpperCase(Locale.ROOT));
    }

    private Map<Long, Integer> getLateMinutesForSecondHalf(LocalDate paymentDate) {
        YearMonth currentPeriod = YearMonth.from(paymentDate);
        YearMonth previousPeriod = currentPeriod.minusMonths(1);
        Map<Long, Integer> minutesByUser = new LinkedHashMap<>();

        addLateMinutes(minutesByUser,
                employeeLateRepository.findByYearAndMonth(previousPeriod.getYear(), previousPeriod.getMonthValue()),
                16, previousPeriod.lengthOfMonth());
        addLateMinutes(minutesByUser,
                employeeLateRepository.findByYearAndMonth(currentPeriod.getYear(), currentPeriod.getMonthValue()),
                1, 15);
        return minutesByUser;
    }

    private Map<Long, Integer> getSubstitutionMinutesForSecondHalf(LocalDate paymentDate) {
        YearMonth currentPeriod = YearMonth.from(paymentDate);
        YearMonth previousPeriod = currentPeriod.minusMonths(1);
        Map<Long, Integer> minutesByUser = new LinkedHashMap<>();

        addSubstitutionMinutes(minutesByUser,
                substitutionLateRepository.findByYearAndMonth(previousPeriod.getYear(), previousPeriod.getMonthValue()),
                16, previousPeriod.lengthOfMonth());
        addSubstitutionMinutes(minutesByUser,
                substitutionLateRepository.findByYearAndMonth(currentPeriod.getYear(), currentPeriod.getMonthValue()),
                1, 15);
        return minutesByUser;
    }

    private void addLateMinutes(
            Map<Long, Integer> minutesByUser,
            List<EmployeeLate> records,
            int firstDay,
            int lastDay) {
        for (EmployeeLate record : records) {
            if (record.getUserId() == null) {
                continue;
            }
            int total = 0;
            for (int day = firstDay; day <= lastDay; day++) {
                total += Objects.requireNonNullElse(record.getMinutesForDay(day), 0);
            }
            minutesByUser.merge(record.getUserId(), total, Integer::sum);
        }
    }

    private void addSubstitutionMinutes(
            Map<Long, Integer> minutesByUser,
            List<SubstitutionLate> records,
            int firstDay,
            int lastDay) {
        for (SubstitutionLate record : records) {
            if (record.getUserId() == null) {
                continue;
            }
            int total = 0;
            for (int day = firstDay; day <= lastDay; day++) {
                total += Objects.requireNonNullElse(record.getMinutesForDay(day), 0);
            }
            minutesByUser.merge(record.getUserId(), total, Integer::sum);
        }
    }

    private boolean isLoanProgramEntryName(String entryName, String programEntryName) {
        return entryName != null
                && programEntryName.toUpperCase(Locale.ROOT).equals(entryName.trim().toUpperCase(Locale.ROOT));
    }

    private List<String> sssLoanEntryNames() {
        return List.of(
                ENTRY_NAME_SSS_SALARY_LOAN,
                ENTRY_NAME_SSS_CALAMITY_LOAN,
                ENTRY_NAME_SSS_EMERGENCY_LOAN,
                ENTRY_NAME_SSS_LOAN);
    }

    private boolean isSssLoanEntryName(String entryName) {
        return entryName != null && sssLoanEntryNames().stream()
                .anyMatch(candidate -> isLoanProgramEntryName(entryName, candidate));
    }

    private List<String> pagibigLoanEntryNames() {
        return List.of(
                ENTRY_NAME_PAGIBIG_SALARY_LOAN,
                ENTRY_NAME_PAGIBIG_CALAMITY_LOAN,
                ENTRY_NAME_PAGIBIG_LOAN);
    }

    private boolean isPagibigLoanEntryName(String entryName) {
        return entryName != null && pagibigLoanEntryNames().stream()
                .anyMatch(candidate -> isLoanProgramEntryName(entryName, candidate));
    }

    private String normalizeSssLoanEntryName(String entryName) {
        return sssLoanEntryNames().stream()
                .filter(candidate -> isLoanProgramEntryName(entryName, candidate))
                .findFirst()
                .orElse(ENTRY_NAME_SSS_LOAN);
    }

    private String normalizePagibigLoanEntryName(String entryName) {
        return pagibigLoanEntryNames().stream()
                .filter(candidate -> isLoanProgramEntryName(entryName, candidate))
                .findFirst()
                .orElse(ENTRY_NAME_PAGIBIG_LOAN);
    }

    private String sssLoanEntryName(Loan loan) {
        String category = loan == null || loan.getLoanCategory() == null
                ? ""
                : loan.getLoanCategory().trim().toUpperCase(Locale.ROOT);
        return switch (category) {
            case "SALARY" -> ENTRY_NAME_SSS_SALARY_LOAN;
            case "CALAMITY" -> ENTRY_NAME_SSS_CALAMITY_LOAN;
            case "EMERGENCY" -> ENTRY_NAME_SSS_EMERGENCY_LOAN;
            default -> ENTRY_NAME_SSS_LOAN;
        };
    }

    private String pagibigLoanEntryName(Loan loan) {
        String category = loan == null || loan.getLoanCategory() == null
                ? ""
                : loan.getLoanCategory().trim().toUpperCase(Locale.ROOT);
        return switch (category) {
            case "SALARY" -> ENTRY_NAME_PAGIBIG_SALARY_LOAN;
            case "CALAMITY" -> ENTRY_NAME_PAGIBIG_CALAMITY_LOAN;
            default -> ENTRY_NAME_PAGIBIG_LOAN;
        };
    }

    // A blank loan type means "SCA": every row booked before the program split
    // was an SCA loan, so only an explicit "SSS" routes to the SSS program.
    private boolean isSssLoan(Loan loan) {
        String type = loan == null || loan.getLoanType() == null ? "" : loan.getLoanType().trim();
        return LOAN_TYPE_SSS.equalsIgnoreCase(type);
    }

    // Only an explicit "PERAA" routes to the Peraa Loan program; blank and every
    // other type stay on the SCA program, matching isSssLoan's contract.
    private boolean isPeraaLoan(Loan loan) {
        String type = loan == null || loan.getLoanType() == null ? "" : loan.getLoanType().trim();
        return LOAN_TYPE_PERAA.equalsIgnoreCase(type);
    }

    // Only an explicit "PAGIBIG" routes to the Pag-ibig Loan program; blank and
    // every other type stay on the SCA program, matching isSssLoan's contract.
    private boolean isPagibigLoan(Loan loan) {
        String type = loan == null || loan.getLoanType() == null ? "" : loan.getLoanType().trim();
        return LOAN_TYPE_PAGIBIG.equalsIgnoreCase(type);
    }

    private List<EmployeePayrollEntry> loadActiveEntries(Long userId) {
        List<EmployeePayrollEntry> entries = employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(userId);
        return entries == null ? Collections.emptyList() : entries;
    }

    private String normalizeAppliesToPeriod(String appliesToPeriod) {
        if (appliesToPeriod == null || appliesToPeriod.isBlank()) {
            return "BOTH";
        }
        String normalized = appliesToPeriod.trim().toUpperCase(Locale.ROOT);
        if (!"BOTH".equals(normalized) && !"FIRST_HALF".equals(normalized) && !"SECOND_HALF".equals(normalized)) {
            throw new IllegalArgumentException("appliesToPeriod must be BOTH, FIRST_HALF, or SECOND_HALF");
        }
        return normalized;
    }

    private String resolveHalfPeriod(LocalDate paymentDate) {
        return paymentDate.getDayOfMonth() <= 15 ? "FIRST_HALF" : "SECOND_HALF";
    }

    private boolean appliesToCurrentHalf(EmployeePayrollEntry entry, String currentHalfPeriod) {
        String appliesTo = normalizeAppliesToPeriod(entry.getAppliesToPeriod());
        return "BOTH".equals(appliesTo) || currentHalfPeriod.equals(appliesTo);
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

}