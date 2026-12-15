package com.sms.main.people.service;

import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import com.sms.main.people.dto.PayrollAlphalistDTO;
import com.sms.main.people.dto.PayrollDraftBatchDTO;
import com.sms.main.people.dto.PayrollDraftResultDTO;
import com.sms.main.people.dto.PayrollGenerationRequestDTO;
import com.sms.main.people.dto.PayrollSummaryDTO;
import com.sms.main.people.entity.EmployeeDetails;
import com.sms.main.people.entity.EmployeeLate;
import com.sms.main.people.entity.Loan;
import com.sms.main.people.entity.Payroll;
import com.sms.main.people.entity.PayrollLineItem;
import com.sms.main.people.entity.SubstitutionLate;
import com.sms.main.people.repository.EmployeePayrollEntryRepository;
import com.sms.main.people.repository.EmployeeDetailsRepository;
import com.sms.main.people.repository.EmployeeLateRepository;
import com.sms.main.people.repository.LoanRepository;
import com.sms.main.people.repository.PayrollDraftBatchProjection;
import com.sms.main.people.repository.PayrollLineItemRepository;
import com.sms.main.people.repository.PayrollRepository;
import com.sms.main.people.repository.PayrollSummaryProjection;
import com.sms.main.people.repository.SubstitutionLateRepository;
import com.sms.main.shared.dto.PayslipDTO;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PayrollServiceTest {

    @Mock
    private PayrollRepository payrollRepository;

    @Mock
    private PayrollLineItemRepository payrollLineItemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmployeeDetailsRepository employeeDetailsRepository;

    @Mock
    private EmployeePayrollEntryRepository employeePayrollEntryRepository;

    @Mock
    private EmployeeLateRepository employeeLateRepository;

    @Mock
    private SubstitutionLateRepository substitutionLateRepository;

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private PayrollService payrollService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(loanRepository.findByEmployeeId(any())).thenReturn(List.of());
    }

    private Payroll samplePayroll(Long id, String employeeName) {
        Payroll payroll = new Payroll();
        payroll.setId(id);
        payroll.setEmployeeName(employeeName);
        payroll.setPosition("Teacher");
        payroll.setSalaryType("Monthly");
        payroll.setAmount(30000.0);
        payroll.setPaymentDate(LocalDate.of(2026, 8, 1));
        payroll.setStatus("Paid");
        payroll.setNotes("Notes");
        return payroll;
    }

    @Test
    void testCreatePayroll() {
        Payroll input = samplePayroll(null, "John Doe");
        Payroll saved = samplePayroll(1L, "John Doe");

        when(payrollRepository.save(input)).thenReturn(saved);

        Payroll result = payrollService.createPayroll(input);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmployeeName()).isEqualTo("John Doe");
        verify(payrollRepository).save(input);
    }

    @Test
    void testGetPayrollsWithoutSearch() {
        Payroll payroll = samplePayroll(2L, "Jane Doe");
        Page<Payroll> page = new PageImpl<>(List.of(payroll), PageRequest.of(0, 10), 1);

        when(payrollRepository.findAllByOrderByIdDesc(PageRequest.of(0, 10))).thenReturn(page);

        Page<Payroll> result = payrollService.getPayrolls(0, 10, null);

        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(payrollRepository).findAllByOrderByIdDesc(PageRequest.of(0, 10));
    }

    @Test
    void alphalistUsesEmployeeTinInsteadOfPayrollEmployeeNumber() {
        Payroll payroll = samplePayroll(1L, "Jane Doe");
        payroll.setUserId(77L);
        payroll.setEmployeeNumber("EMP-0077");
        payroll.setTaxAmount(1000.0);
        List<Payroll> payrolls = List.of(payroll);
        EmployeeDetails details = new EmployeeDetails();
        details.setUserId(77L);
        details.setTinNumber("123-456-789-000");
        PayrollLineItem taxableSalary = new PayrollLineItem();
        taxableSalary.setPayrollId(1L);
        taxableSalary.setItemName("Basic Salary");
        taxableSalary.setEntryType("DEBIT");
        taxableSalary.setAmount(30000.0);

        when(payrollRepository.findAllByOrderByEmployeeNameAsc()).thenReturn(payrolls);
        when(employeeDetailsRepository.findByUserIdIn(List.of(77L))).thenReturn(List.of(details));
        when(payrollLineItemRepository.findByPayrollIdInOrderByIdAsc(List.of(1L)))
                .thenReturn(List.of(taxableSalary));

        Page<PayrollAlphalistDTO> result =
                payrollService.getPayrollAlphalist(0, 25, null, null);

        assertThat(result.getContent()).singleElement()
                .extracting(PayrollAlphalistDTO::getTaxIdNumber)
                .isEqualTo("123-456-789-000");
        assertThat(result.getContent().get(0).getTaxDue()).isEqualTo(1375.05);
        assertThat(result.getContent().get(0).getTaxWithheld()).isEqualTo(1000.0);
        assertThat(result.getContent().get(0).getCollectible()).isEqualTo(375.05);
    }

    @Test
    void alphalistCollectibleIsNegativeWhenTaxWithheldExceedsTaxDue() {
        Payroll payroll = samplePayroll(1L, "Jane Doe");
        payroll.setUserId(77L);
        payroll.setTaxAmount(1500.0);
        PayrollLineItem taxableSalary = new PayrollLineItem();
        taxableSalary.setPayrollId(1L);
        taxableSalary.setItemName("Basic Salary");
        taxableSalary.setEntryType("DEBIT");
        taxableSalary.setAmount(30000.0);

        when(payrollRepository.findAllByOrderByEmployeeNameAsc()).thenReturn(List.of(payroll));
        when(employeeDetailsRepository.findByUserIdIn(List.of(77L))).thenReturn(List.of());
        when(payrollLineItemRepository.findByPayrollIdInOrderByIdAsc(List.of(1L)))
                .thenReturn(List.of(taxableSalary));

        Page<PayrollAlphalistDTO> result =
                payrollService.getPayrollAlphalist(0, 25, null, null);

        assertThat(result.getContent()).singleElement()
                .extracting(PayrollAlphalistDTO::getCollectible)
                .isEqualTo(-124.95);
    }

    @Test
    void alphalistGroupsEmployeeRecordsBeforePagination() {
        Payroll firstPayroll = samplePayroll(1L, "Jane Doe");
        firstPayroll.setUserId(77L);
        firstPayroll.setGrossPay(30000.0);
        Payroll secondPayroll = samplePayroll(2L, "Jane Doe");
        secondPayroll.setUserId(77L);
        secondPayroll.setGrossPay(10000.0);
        Payroll otherEmployee = samplePayroll(3L, "John Doe");
        otherEmployee.setUserId(88L);
        otherEmployee.setGrossPay(5000.0);
        when(payrollRepository.findAllByOrderByEmployeeNameAsc())
                .thenReturn(List.of(firstPayroll, secondPayroll, otherEmployee));
        when(employeeDetailsRepository.findByUserIdIn(List.of(77L, 88L))).thenReturn(List.of());
        when(payrollLineItemRepository.findByPayrollIdInOrderByIdAsc(List.of(1L, 2L, 3L)))
                .thenReturn(List.of());

        Page<PayrollAlphalistDTO> firstPage =
                payrollService.getPayrollAlphalist(0, 1, null, null);
        Page<PayrollAlphalistDTO> secondPage =
                payrollService.getPayrollAlphalist(1, 1, null, null);

        assertThat(firstPage.getTotalElements()).isEqualTo(2);
        assertThat(firstPage.getTotalPages()).isEqualTo(2);
        assertThat(firstPage.getContent()).singleElement()
                .satisfies(employee -> {
                    assertThat(employee.getEmployeeName()).isEqualTo("Jane Doe");
                    assertThat(employee.getGrossCompensationIncome()).isEqualTo(40000.0);
                });
        assertThat(secondPage.getContent()).singleElement()
                .satisfies(employee -> {
                    assertThat(employee.getEmployeeName()).isEqualTo("John Doe");
                    assertThat(employee.getGrossCompensationIncome()).isEqualTo(5000.0);
                });
    }

    @Test
    void alphalistCapsNonTaxable13thMonthAtNinetyThousandPerEmployeePerYear() {
        Payroll firstPayroll = samplePayroll(1L, "Jane Doe");
        firstPayroll.setUserId(77L);
        firstPayroll.setPaymentDate(LocalDate.of(2026, 3, 1));
        Payroll secondPayroll = samplePayroll(2L, "Jane Doe");
        secondPayroll.setUserId(77L);
        secondPayroll.setPaymentDate(LocalDate.of(2026, 12, 1));
        Payroll nextYearPayroll = samplePayroll(3L, "Jane Doe");
        nextYearPayroll.setUserId(77L);
        nextYearPayroll.setPaymentDate(LocalDate.of(2027, 3, 1));

        List<PayrollLineItem> lineItems = List.of(
                thirteenthMonthLineItem(1L, 50000.0),
                thirteenthMonthLineItem(2L, 50000.0),
                thirteenthMonthLineItem(3L, 20000.0));
        when(payrollRepository.findAllByOrderByEmployeeNameAsc())
                .thenReturn(List.of(secondPayroll, nextYearPayroll, firstPayroll));
        when(employeeDetailsRepository.findByUserIdIn(List.of(77L))).thenReturn(List.of());
        when(payrollLineItemRepository.findByPayrollIdInOrderByIdAsc(List.of(2L, 3L, 1L)))
                .thenReturn(lineItems);

        Page<PayrollAlphalistDTO> result =
                payrollService.getPayrollAlphalist(0, 25, null, null);

        assertThat(result.getContent()).singleElement().satisfies(employee -> {
            assertThat(employee.getNonTaxable13thMonthPay()).isEqualTo(110000.0);
            assertThat(employee.getTaxable13thMonthPay()).isEqualTo(10000.0);
            assertThat(employee.getTaxableIncome()).isEqualTo(10000.0);
        });
    }

    private PayrollLineItem thirteenthMonthLineItem(Long payrollId, double amount) {
        PayrollLineItem lineItem = new PayrollLineItem();
        lineItem.setPayrollId(payrollId);
        lineItem.setItemName("13th Month Pay");
        lineItem.setEntryType("CREDIT");
        lineItem.setAmount(amount);
        return lineItem;
    }

    @Test
    void testGetPayrollsWithSearch() {
        Payroll payroll = samplePayroll(3L, "Ana Cruz");
        Page<Payroll> page = new PageImpl<>(List.of(payroll), PageRequest.of(0, 10), 1);

        when(payrollRepository.findByEmployeeNameContainingIgnoreCaseOrderByIdDesc("ana", PageRequest.of(0, 10))).thenReturn(page);

        Page<Payroll> result = payrollService.getPayrolls(0, 10, "ana");

        assertThat(result.getContent().get(0).getEmployeeName()).isEqualTo("Ana Cruz");
        verify(payrollRepository).findByEmployeeNameContainingIgnoreCaseOrderByIdDesc("ana", PageRequest.of(0, 10));
    }

    @Test
    void testGetPayrollByIdFound() {
        Payroll payroll = samplePayroll(4L, "Maria Santos");
        when(payrollRepository.findById(4L)).thenReturn(Optional.of(payroll));

        Payroll result = payrollService.getPayrollById(4L);

        assertThat(result.getEmployeeName()).isEqualTo("Maria Santos");
        verify(payrollRepository).findById(4L);
    }

    @Test
    void testGetPayrollByIdNotFound() {
        when(payrollRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> payrollService.getPayrollById(99L));
        verify(payrollRepository).findById(99L);
    }

    @Test
    void testUpdatePayrollSuccess() {
        Payroll existing = samplePayroll(5L, "Old Name");
        Payroll payload = samplePayroll(null, "New Name");

        when(payrollRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(payrollRepository.save(existing)).thenReturn(existing);

        Payroll result = payrollService.updatePayroll(5L, payload);

        assertThat(result.getEmployeeName()).isEqualTo("New Name");
        assertThat(result.getAmount()).isEqualTo(30000.0);
        verify(payrollRepository).findById(5L);
        verify(payrollRepository).save(existing);
    }

    @Test
    void testUpdatePayrollNotFound() {
        when(payrollRepository.findById(100L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> payrollService.updatePayroll(100L, samplePayroll(null, "X")));
        verify(payrollRepository).findById(100L);
        verify(payrollRepository, never()).save(any(Payroll.class));
    }

    @Test
    void testDeletePayrollSuccess() {
        when(payrollRepository.existsById(6L)).thenReturn(true);

        payrollService.deletePayroll(6L);

        verify(payrollRepository).existsById(6L);
        verify(payrollRepository).deleteById(6L);
    }

    @Test
    void testDeletePayrollNotFound() {
        when(payrollRepository.existsById(101L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> payrollService.deletePayroll(101L));

        verify(payrollRepository).existsById(101L);
        verify(payrollRepository, never()).deleteById(any());
    }

    @Test
    void testComputeMonthlyWithholdingTax_trainBracket2() {
        double tax = payrollService.computeMonthlyWithholdingTax(25000.0);
        assertThat(tax).isEqualTo((25000.0 - 20833.0) * 0.15);
    }

    @Test
    void testGeneratePayrollsForSelectedEmployees() {
        User employee = new User();
        employee.setId(10L);
        employee.setFirstName("Ana");
        employee.setLastName("Cruz");
        employee.setEmployeeNumber("EMP-010");
        employee.setRole(Roles.TEACHER);
        employee.setStatus("ACTIVE");
        employee.setIsEmployee(true);
        employee.setBasicSalary(20000.0);
        employee.setAllowance(2000.0);
        employee.setSss(900.0);
        employee.setPhilhealth(500.0);
        employee.setPagibig(200.0);

        Payroll saved = new Payroll();
        saved.setId(100L);
        saved.setUserId(10L);
        saved.setEmployeeNumber("EMP-010");
        saved.setEmployeeName("Ana Cruz");
        saved.setPosition("TEACHER");
        saved.setSalaryType("Monthly");
        saved.setPaymentDate(LocalDate.of(2026, 9, 15));
        saved.setStatus("Generated");
        saved.setGrossPay(22000.0);
        saved.setTaxAmount(175.05);
        saved.setNetPay(21824.95);
        saved.setAmount(21824.95);

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(10L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 9, 15));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any())).thenReturn(List.of(employee));
        when(payrollRepository.save(any(Payroll.class))).thenReturn(saved);

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        assertThat(result.getPayslips().get(0).getPayrollId()).isEqualTo(100L);
        assertThat(result.getPayslips().get(0).getEmployeeName()).isEqualTo("Ana Cruz");
        assertThat(result.getPayslips().get(0).getLineItems()).hasSize(6);
        assertThat(result.getSkippedEmployees()).isEmpty();

        verify(userRepository).findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any());
        verify(payrollRepository).save(any(Payroll.class));
        verify(payrollLineItemRepository).saveAll(any());
    }

    @Test
    void testGeneratePayrollsSkipsEmployeesWithMissingCompensation() {
        // One employee is complete, one is missing compensation entirely. The
        // complete one must still be drafted instead of the whole run failing.
        User complete = eligibleEmployee(12L, "Hannah", "Ferrer", 30000.0, 6000.0);
        User incomplete = new User();
        incomplete.setId(11L);
        incomplete.setFirstName("Christopher");
        incomplete.setLastName("Ferrer");
        incomplete.setEmployeeNumber("EMP-011");
        incomplete.setRole(Roles.LIBRARIAN);
        incomplete.setStatus("ACTIVE");
        incomplete.setIsEmployee(true);

        Payroll saved = new Payroll();
        saved.setId(200L);
        saved.setUserId(12L);
        saved.setEmployeeName("Hannah Ferrer");
        saved.setSalaryType("Monthly");
        saved.setPaymentDate(LocalDate.of(2026, 9, 15));

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(11L, 12L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 9, 15));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(incomplete, complete));
        when(payrollRepository.save(any(Payroll.class))).thenReturn(saved);

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        assertThat(result.getPayslips().get(0).getEmployeeName()).isEqualTo("Hannah Ferrer");
        assertThat(result.getSkippedEmployees())
                .containsExactly("Christopher Ferrer - basic salary is not set");
    }

    @Test
    void testGeneratePayrollsForSelectedEmployees_biWeeklySplitsCompensation() {
        User employee = new User();
        employee.setId(20L);
        employee.setFirstName("Mia");
        employee.setLastName("Reyes");
        employee.setEmployeeNumber("EMP-020");
        employee.setRole(Roles.STAFF);
        employee.setStatus("ACTIVE");
        employee.setIsEmployee(true);
        employee.setBasicSalary(10000.0);
        employee.setAllowance(2000.0);
        employee.setSss(500.0);
        employee.setPhilhealth(300.0);
        employee.setPagibig(200.0);

        Payroll saved = new Payroll();
        saved.setId(200L);
        saved.setUserId(20L);
        saved.setEmployeeNumber("EMP-020");
        saved.setEmployeeName("Mia Reyes");
        saved.setPosition("STAFF");
        saved.setSalaryType("Bi-Weekly");
        saved.setPaymentDate(LocalDate.of(2026, 9, 20));
        saved.setStatus("Generated");
        saved.setGrossPay(6000.0);
        saved.setTaxAmount(0.0);
        saved.setNetPay(6000.0);
        saved.setAmount(6000.0);

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(20L));
        request.setSalaryType("Bi-Weekly");
        request.setPaymentDate(LocalDate.of(2026, 9, 20));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any())).thenReturn(List.of(employee));
        when(payrollRepository.save(any(Payroll.class))).thenReturn(saved);

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        assertThat(result.getPayslips().get(0).getLineItems()).hasSize(4);
        assertThat(result.getPayslips().get(0).getGrossPay()).isEqualTo(6000.0);

        ArgumentCaptor<Payroll> payrollCaptor = ArgumentCaptor.forClass(Payroll.class);
        verify(payrollRepository).save(payrollCaptor.capture());
        Payroll toSave = payrollCaptor.getValue();
        assertThat(toSave.getGrossPay()).isEqualTo(6000.0);
        assertThat(toSave.getNetPay()).isEqualTo(5800.0);
    }

    @Test
    void testGeneratePayrollsStoresDraftStatus() {
        User employee = eligibleEmployee(10L, "Ana", "Cruz", 20000.0, 2000.0);

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(10L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 9, 15));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any())).thenReturn(List.of(employee));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        payrollService.generatePayrolls(request);

        ArgumentCaptor<Payroll> captor = ArgumentCaptor.forClass(Payroll.class);
        verify(payrollRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(PayrollService.PAYROLL_STATUS_DRAFT);
        assertThat(captor.getValue().getPublishedAt()).isNull();
    }

    @Test
    void testGetPayslipsForUserHidesDrafts() {
        Payroll draft = samplePayroll(9L, "Ana Cruz");
        draft.setUserId(5L);
        draft.setStatus(PayrollService.PAYROLL_STATUS_DRAFT);
        Payroll published = samplePayroll(10L, "Ana Cruz");
        published.setUserId(5L);
        published.setStatus(PayrollService.PAYROLL_STATUS_PUBLISHED);

        when(payrollRepository.findByUserIdOrderByIdDesc(5L)).thenReturn(List.of(draft, published));
        when(payrollRepository.findById(9L)).thenReturn(Optional.of(draft));
        when(payrollRepository.findById(10L)).thenReturn(Optional.of(published));
        when(payrollLineItemRepository.findByPayrollIdOrderByIdAsc(any())).thenReturn(List.of());

        List<PayslipDTO> result = payrollService.getPayslipsForUser(5L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPayrollId()).isEqualTo(10L);
    }

    @Test
    void testGetPayslipsForUserKeepsLegacyGeneratedRows() {
        Payroll legacy = samplePayroll(9L, "Ana Cruz");
        legacy.setUserId(5L);
        legacy.setStatus(PayrollService.PAYROLL_STATUS_GENERATED);

        when(payrollRepository.findByUserIdOrderByIdDesc(5L)).thenReturn(List.of(legacy));
        when(payrollRepository.findById(9L)).thenReturn(Optional.of(legacy));
        when(payrollLineItemRepository.findByPayrollIdOrderByIdAsc(any())).thenReturn(List.of());

        assertThat(payrollService.getPayslipsForUser(5L)).hasSize(1);
    }

    @Test
    void testGetPayslipsForEmployeeHidesDrafts() {
        Payroll draft = samplePayroll(9L, "Ana Cruz");
        draft.setEmployeeNumber("EMP-001");
        draft.setStatus(PayrollService.PAYROLL_STATUS_DRAFT);
        Payroll published = samplePayroll(10L, "Ana Cruz");
        published.setEmployeeNumber("EMP-001");
        published.setStatus(PayrollService.PAYROLL_STATUS_PUBLISHED);

        when(payrollRepository.findByEmployeeNumberOrderByIdDesc("EMP-001")).thenReturn(List.of(draft, published));
        when(payrollRepository.findById(9L)).thenReturn(Optional.of(draft));
        when(payrollRepository.findById(10L)).thenReturn(Optional.of(published));
        when(payrollLineItemRepository.findByPayrollIdOrderByIdAsc(any())).thenReturn(List.of());

        List<PayslipDTO> result = payrollService.getPayslipsForEmployee("EMP-001");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPayrollId()).isEqualTo(10L);
    }

    @Test
    void testGetPayslipsForEmployeeEmpty() {
        when(payrollRepository.findByEmployeeNumberOrderByIdDesc("EMP-404")).thenReturn(List.of());

        assertThat(payrollService.getPayslipsForEmployee("EMP-404")).isEmpty();
    }

    @Test
    void testPublishPayrollBatchReleasesDrafts() {
        LocalDate paymentDate = LocalDate.of(2026, 9, 15);
        User employee = eligibleEmployee(10L, "Ana", "Cruz", 20000.0, 2000.0);
        Payroll draft = draftFor(100L, 10L, "Ana Cruz", paymentDate, expectedMonthlyNet(employee));

        when(payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(paymentDate, "Monthly"))
                .thenReturn(List.of(draft));
        when(userRepository.findById(10L)).thenReturn(Optional.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(10L)).thenReturn(List.of());

        Map<String, Object> result = payrollService.publishPayrollBatch(paymentDate, "Monthly", false);

        assertThat(result.get("published")).isEqualTo(1);
        assertThat(result.get("requiresForce")).isEqualTo(false);
        assertThat(draft.getStatus()).isEqualTo(PayrollService.PAYROLL_STATUS_PUBLISHED);
        assertThat(draft.getPublishedAt()).isNotNull();
        verify(payrollRepository).saveAll(List.of(draft));
    }

    @Test
    void testPublishPayrollBatchAppliesSssCategoryDeductionToMatchingLoan() {
        LocalDate paymentDate = LocalDate.of(2026, 9, 15);
        Payroll draft = draftFor(101L, 15L, "Christopher Ferrer", paymentDate, 25000.0);
        PayrollLineItem calamityDeduction = new PayrollLineItem();
        calamityDeduction.setPayrollId(101L);
        calamityDeduction.setItemName("SSS Calamity Loan");
        calamityDeduction.setEntryType("DEBIT");
        calamityDeduction.setAmount(250.0);

        Loan salary = new Loan();
        salary.setId(31L);
        salary.setEmployeeId(15L);
        salary.setLoanType("SSS");
        salary.setLoanCategory("SALARY");
        salary.setLoanAmount(1000.0);
        salary.setAmountPaid(0.0);
        salary.setRemainingBalance(1000.0);
        salary.setStatus("APPROVED");
        Loan calamity = new Loan();
        calamity.setId(32L);
        calamity.setEmployeeId(15L);
        calamity.setLoanType("SSS");
        calamity.setLoanCategory("CALAMITY");
        calamity.setLoanAmount(1000.0);
        calamity.setAmountPaid(0.0);
        calamity.setRemainingBalance(1000.0);
        calamity.setStatus("APPROVED");

        when(payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(paymentDate, "Monthly"))
                .thenReturn(List.of(draft));
        when(payrollLineItemRepository.findByPayrollIdOrderByIdAsc(101L))
                .thenReturn(List.of(calamityDeduction));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(salary, calamity));
        Loan[] paymentReceipt = new Loan[1];
        when(loanRepository.saveAll(any())).thenAnswer(invocation -> {
            Iterable<Loan> savedLoans = invocation.getArgument(0);
            for (Loan savedLoan : savedLoans) {
                if ("PAYMENT".equals(savedLoan.getStatus())) {
                    paymentReceipt[0] = savedLoan;
                }
            }
            return savedLoans;
        });

        Map<String, Object> result = payrollService.publishPayrollBatch(paymentDate, "Monthly", true);

        assertThat(result.get("published")).isEqualTo(1);
        assertThat(salary.getAmountPaid()).isZero();
        assertThat(salary.getRemainingBalance()).isEqualTo(1000.0);
        assertThat(calamity.getAmountPaid()).isEqualTo(250.0);
        assertThat(calamity.getRemainingBalance()).isEqualTo(750.0);
        assertThat(paymentReceipt[0].getLoanType()).isEqualTo("SSS");
        assertThat(paymentReceipt[0].getLoanCategory()).isEqualTo("CALAMITY");
        verify(loanRepository, times(2)).saveAll(any());
    }

    @Test
    void testPublishPayrollBatchAppliesPagibigCategoryDeductionToMatchingLoan() {
        LocalDate paymentDate = LocalDate.of(2026, 9, 15);
        Payroll draft = draftFor(102L, 15L, "Christopher Ferrer", paymentDate, 25000.0);
        PayrollLineItem calamityDeduction = new PayrollLineItem();
        calamityDeduction.setPayrollId(102L);
        calamityDeduction.setItemName("Pag-ibig Calamity Loan");
        calamityDeduction.setEntryType("DEBIT");
        calamityDeduction.setAmount(250.0);

        Loan salary = pagibigMasterLoan(43L, 1000.0, 0.0, 1000.0);
        salary.setLoanCategory("SALARY");
        Loan calamity = pagibigMasterLoan(44L, 1000.0, 0.0, 1000.0);
        calamity.setLoanCategory("CALAMITY");

        when(payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(paymentDate, "Monthly"))
                .thenReturn(List.of(draft));
        when(payrollLineItemRepository.findByPayrollIdOrderByIdAsc(102L))
                .thenReturn(List.of(calamityDeduction));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(salary, calamity));
        Loan[] paymentReceipt = new Loan[1];
        when(loanRepository.saveAll(any())).thenAnswer(invocation -> {
            Iterable<Loan> savedLoans = invocation.getArgument(0);
            for (Loan savedLoan : savedLoans) {
                if ("PAYMENT".equals(savedLoan.getStatus())) {
                    paymentReceipt[0] = savedLoan;
                }
            }
            return savedLoans;
        });

        Map<String, Object> result = payrollService.publishPayrollBatch(paymentDate, "Monthly", true);

        assertThat(result.get("published")).isEqualTo(1);
        assertThat(salary.getAmountPaid()).isZero();
        assertThat(salary.getRemainingBalance()).isEqualTo(1000.0);
        assertThat(calamity.getAmountPaid()).isEqualTo(250.0);
        assertThat(calamity.getRemainingBalance()).isEqualTo(750.0);
        assertThat(paymentReceipt[0].getLoanType()).isEqualTo("PAGIBIG");
        assertThat(paymentReceipt[0].getLoanCategory()).isEqualTo("CALAMITY");
        verify(loanRepository, times(2)).saveAll(any());
    }

    @Test
    void testPublishPayrollBatchRefusesWhenFiguresDrifted() {
        LocalDate paymentDate = LocalDate.of(2026, 9, 15);
        // Draft was taken at a 20000 basic salary, but the employee now earns 30000.
        User employee = eligibleEmployee(10L, "Ana", "Cruz", 30000.0, 2000.0);
        Payroll draft = draftFor(100L, 10L, "Ana Cruz", paymentDate, expectedMonthlyNet(
                eligibleEmployee(10L, "Ana", "Cruz", 20000.0, 2000.0)));

        when(payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(paymentDate, "Monthly"))
                .thenReturn(List.of(draft));
        when(userRepository.findById(10L)).thenReturn(Optional.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(10L)).thenReturn(List.of());

        Map<String, Object> result = payrollService.publishPayrollBatch(paymentDate, "Monthly", false);

        assertThat(result.get("published")).isEqualTo(0);
        assertThat(result.get("requiresForce")).isEqualTo(true);
        assertThat((List<String>) result.get("driftedEmployees")).containsExactly("Ana Cruz");
        // The draft is left untouched so the reviewed figures are not lost.
        assertThat(draft.getStatus()).isEqualTo(PayrollService.PAYROLL_STATUS_DRAFT);
        assertThat(draft.getPublishedAt()).isNull();
        verify(payrollRepository, never()).saveAll(any());
    }

    @Test
    void testPublishPayrollBatchForceOverridesDrift() {
        LocalDate paymentDate = LocalDate.of(2026, 9, 15);
        Payroll draft = draftFor(100L, 10L, "Ana Cruz", paymentDate, 12345.0);

        when(payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(paymentDate, "Monthly"))
                .thenReturn(List.of(draft));

        Map<String, Object> result = payrollService.publishPayrollBatch(paymentDate, "Monthly", true);

        assertThat(result.get("published")).isEqualTo(1);
        assertThat(result.get("requiresForce")).isEqualTo(false);
        assertThat(draft.getStatus()).isEqualTo(PayrollService.PAYROLL_STATUS_PUBLISHED);
    }

    @Test
    void testPublishPayrollBatchIgnoresAlreadyPublishedRows() {
        LocalDate paymentDate = LocalDate.of(2026, 9, 15);
        Payroll published = draftFor(100L, 10L, "Ana Cruz", paymentDate, 5000.0);
        published.setStatus(PayrollService.PAYROLL_STATUS_PUBLISHED);

        when(payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(paymentDate, "Monthly"))
                .thenReturn(List.of(published));

        Map<String, Object> result = payrollService.publishPayrollBatch(paymentDate, "Monthly", false);

        assertThat(result.get("drafts")).isEqualTo(0);
        assertThat(result.get("published")).isEqualTo(0);
        assertThat(result.get("skippedAlreadyProcessed")).isEqualTo(1);
        verify(payrollRepository, never()).saveAll(any());
    }

    @Test
    void testGetPendingDraftBatchesReturnsDraftsOnly() {
        PayrollDraftBatchProjection projection = mock(PayrollDraftBatchProjection.class);
        when(projection.getPaymentDate()).thenReturn(LocalDate.of(2026, 9, 30));
        when(projection.getSalaryType()).thenReturn("Monthly");
        when(projection.getDraftCount()).thenReturn(2L);
        when(projection.getTotalNetPay()).thenReturn(50000.0);

        when(payrollRepository.findPendingDraftBatches()).thenReturn(List.of(projection));

        List<PayrollDraftBatchDTO> result = payrollService.getPendingDraftBatches();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPaymentDate()).isEqualTo(LocalDate.of(2026, 9, 30));
        assertThat(result.get(0).getSalaryType()).isEqualTo("Monthly");
        assertThat(result.get(0).getDraftCount()).isEqualTo(2L);
        assertThat(result.get(0).getTotalNetPay()).isEqualTo(50000.0);
    }

    @Test
    void testGetPendingDraftBatchesEmptyWhenAllPublished() {
        when(payrollRepository.findPendingDraftBatches()).thenReturn(List.of());

        assertThat(payrollService.getPendingDraftBatches()).isEmpty();
    }

    @Test
    void generateBiWeeklySecondHalfIncludesLateMinutesFromBothMonths() {
        User employee = eligibleEmployee(20L, "Ana", "Cruz", 22000.0, 0.0);
        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeLate previousMonth = new EmployeeLate();
        previousMonth.setUserId(employee.getId());
        previousMonth.setYear(2026);
        previousMonth.setMonth(8);
        previousMonth.setD20(60);
        EmployeeLate currentMonth = new EmployeeLate();
        currentMonth.setUserId(employee.getId());
        currentMonth.setYear(2026);
        currentMonth.setMonth(9);
        currentMonth.setD1(420);
        when(employeeLateRepository.findByYearAndMonth(2026, 8)).thenReturn(List.of(previousMonth));
        when(employeeLateRepository.findByYearAndMonth(2026, 9)).thenReturn(List.of(currentMonth));

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(employee.getId()));
        request.setPaymentDate(LocalDate.of(2026, 9, 20));
        request.setSalaryType("Bi-Weekly");

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        PayslipDTO payslip = result.getPayslips().get(0);
        assertThat(payslip.getNetPay()).isEqualTo(9800.0);
        assertThat(payslip.getLineItems())
                .anySatisfy(item -> {
                    assertThat(item.getItemName()).isEqualTo("Late Deduction");
                    assertThat(item.getEntryType()).isEqualTo("DEBIT");
                    assertThat(item.getAmount()).isEqualTo(1000.0);
                });
        verify(employeeLateRepository).findByYearAndMonth(2026, 8);
        verify(employeeLateRepository).findByYearAndMonth(2026, 9);
    }

    @Test
    void generateFirstHalfDoesNotLoadLateRecords() {
        User employee = eligibleEmployee(21L, "Sam", "Lee", 22000.0, 0.0);
        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(employee.getId()));
        request.setPaymentDate(LocalDate.of(2026, 9, 10));
        request.setSalaryType("Bi-Weekly");

        payrollService.generatePayrolls(request);

        verify(employeeLateRepository, never()).findByYearAndMonth(anyInt(), anyInt());
        verify(substitutionLateRepository, never()).findByYearAndMonth(anyInt(), anyInt());
    }

    @Test
    void generateBiWeeklySecondHalfIncludesSubstitutionMinutesAsCredit() {
        User employee = eligibleEmployee(22L, "Jamie", "Reyes", 22000.0, 0.0);
        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubstitutionLate previousMonth = new SubstitutionLate();
        previousMonth.setUserId(employee.getId());
        previousMonth.setYear(2026);
        previousMonth.setMonth(8);
        previousMonth.setD20(60);
        SubstitutionLate currentMonth = new SubstitutionLate();
        currentMonth.setUserId(employee.getId());
        currentMonth.setYear(2026);
        currentMonth.setMonth(9);
        currentMonth.setD1(420);
        when(substitutionLateRepository.findByYearAndMonth(2026, 8)).thenReturn(List.of(previousMonth));
        when(substitutionLateRepository.findByYearAndMonth(2026, 9)).thenReturn(List.of(currentMonth));

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(employee.getId()));
        request.setPaymentDate(LocalDate.of(2026, 9, 20));
        request.setSalaryType("Bi-Weekly");

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        PayslipDTO payslip = result.getPayslips().get(0);
        assertThat(payslip.getGrossPay()).isEqualTo(12000.0);
        assertThat(payslip.getNetPay()).isEqualTo(11800.0);
        assertThat(payslip.getLineItems())
                .anySatisfy(item -> {
                    assertThat(item.getItemName()).isEqualTo("Substitution Credit");
                    assertThat(item.getEntryType()).isEqualTo("CREDIT");
                    assertThat(item.getAmount()).isEqualTo(1000.0);
                });
        verify(substitutionLateRepository).findByYearAndMonth(2026, 8);
        verify(substitutionLateRepository).findByYearAndMonth(2026, 9);
    }

    @Test
    void publishRecalculationIncludesSubstitutionCreditFromMonthlyRecords() {
        LocalDate paymentDate = LocalDate.of(2026, 9, 20);
        User employee = eligibleEmployee(23L, "Jamie", "Reyes", 22000.0, 0.0);
        Payroll draft = draftFor(123L, employee.getId(), "Jamie Reyes", paymentDate, 11800.0);
        draft.setSalaryType("Bi-Weekly");

        SubstitutionLate previousMonth = new SubstitutionLate();
        previousMonth.setUserId(employee.getId());
        previousMonth.setD20(60);
        SubstitutionLate currentMonth = new SubstitutionLate();
        currentMonth.setUserId(employee.getId());
        currentMonth.setD1(420);
        when(payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(paymentDate, "Bi-Weekly"))
                .thenReturn(List.of(draft));
        when(userRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(employee.getId()))
                .thenReturn(List.of());
        when(substitutionLateRepository.findByYearAndMonth(2026, 8)).thenReturn(List.of(previousMonth));
        when(substitutionLateRepository.findByYearAndMonth(2026, 9)).thenReturn(List.of(currentMonth));

        Map<String, Object> result = payrollService.publishPayrollBatch(paymentDate, "Bi-Weekly", false);

        assertThat(result.get("published")).isEqualTo(1);
        assertThat(result.get("requiresForce")).isEqualTo(false);
    }

    private User eligibleEmployee(Long id, String first, String last, double basic, double allowance) {
        User user = new User();
        user.setId(id);
        user.setFirstName(first);
        user.setLastName(last);
        user.setRole(Roles.TEACHER);
        user.setStatus("ACTIVE");
        user.setIsEmployee(true);
        user.setBasicSalary(basic);
        user.setAllowance(allowance);
        user.setSss(900.0);
        user.setPhilhealth(500.0);
        user.setPagibig(200.0);
        return user;
    }

    private Payroll draftFor(Long id, Long userId, String name, LocalDate paymentDate, double net) {
        Payroll payroll = new Payroll();
        payroll.setId(id);
        payroll.setUserId(userId);
        payroll.setEmployeeName(name);
        payroll.setSalaryType("Monthly");
        payroll.setPaymentDate(paymentDate);
        payroll.setStatus(PayrollService.PAYROLL_STATUS_DRAFT);
        payroll.setNetPay(net);
        return payroll;
    }

    // Mirrors the monthly computation the service performs, so a test can state the
    // net pay a draft should hold for a given set of compensation figures.
    private double expectedMonthlyNet(User user) {
        double gross = user.getBasicSalary() + user.getAllowance();
        double contributions = user.getSss() + user.getPhilhealth() + user.getPagibig();
        double taxable = Math.max(0.0, gross - contributions);
        double tax = taxable <= 20833.0 ? 0.0 : (taxable - 20833.0) * 0.15;
        return Math.round((gross - contributions - tax) * 100.0) / 100.0;
    }

    @Test
    void testGetPayrollSummariesGroupsAndPaginates() {
        PayrollSummaryProjection projection = mock(PayrollSummaryProjection.class);
        when(projection.getPaymentDate()).thenReturn(LocalDate.of(2026, 9, 15));
        when(projection.getSalaryType()).thenReturn("Monthly");
        when(projection.getNotes()).thenReturn("Auto-generated payslip");
        when(projection.getEmployeeCount()).thenReturn(2L);
        when(projection.getTotalGrossPay()).thenReturn(60000.0);
        when(projection.getTotalTaxAmount()).thenReturn(1000.0);
        when(projection.getTotalNetPay()).thenReturn(59000.0);
        when(projection.getStatus()).thenReturn("Generated");

        when(payrollRepository.findPayrollSummaries()).thenReturn(List.of(projection));

        Page<PayrollSummaryDTO> result = payrollService.getPayrollSummaries(0, 10, null);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getSalaryType()).isEqualTo("Monthly");
        assertThat(result.getContent().get(0).getEmployeeCount()).isEqualTo(2L);
        assertThat(result.getContent().get(0).getTotalNetPay()).isEqualTo(59000.0);
        verify(payrollRepository).findPayrollSummaries();
    }

    @Test
    void testPayPeriodLabelStripsDraftPrefix() {
        // Rows written during the draft/publish split carried a status phrase in the
        // notes, which must not leak into the Pay Period shown in the batch header.
        PayrollSummaryProjection projection = mock(PayrollSummaryProjection.class);
        when(projection.getPaymentDate()).thenReturn(LocalDate.of(2026, 10, 15));
        when(projection.getSalaryType()).thenReturn("Bi-Weekly");
        when(projection.getNotes()).thenReturn("Draft payslip - awaiting release - Second Half of the Month, Week 40");
        when(projection.getEmployeeCount()).thenReturn(3L);
        when(projection.getTotalGrossPay()).thenReturn(90000.0);
        when(projection.getTotalTaxAmount()).thenReturn(2000.0);
        when(projection.getTotalNetPay()).thenReturn(88000.0);
        when(projection.getStatus()).thenReturn("Published");

        when(payrollRepository.findPayrollSummaries()).thenReturn(List.of(projection));

        Page<PayrollSummaryDTO> result = payrollService.getPayrollSummaries(0, 10, null);

        assertThat(result.getContent().get(0).getPayPeriodLabel())
                .isEqualTo("Second Half of the Month, Week 40");
    }

    @Test
    void testGeneratePayrollsStoresBarePayPeriodLabelInNotes() {
        User employee = eligibleEmployee(10L, "Ana", "Cruz", 20000.0, 2000.0);

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(10L));
        request.setSalaryType("Bi-Weekly");
        request.setPaymentDate(LocalDate.of(2026, 10, 20));
        request.setPayPeriodLabel("Second Half of the Month, Week 40");

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any())).thenReturn(List.of(employee));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        payrollService.generatePayrolls(request);

        ArgumentCaptor<Payroll> captor = ArgumentCaptor.forClass(Payroll.class);
        verify(payrollRepository).save(captor.capture());
        assertThat(captor.getValue().getNotes()).isEqualTo("Second Half of the Month, Week 40");
    }

    @Test
    void testGetPayrollSummariesFiltersBySearch() {
        PayrollSummaryProjection projection = mock(PayrollSummaryProjection.class);
        when(projection.getPaymentDate()).thenReturn(LocalDate.of(2026, 9, 15));
        when(projection.getSalaryType()).thenReturn("Bi-Weekly");
        when(projection.getNotes()).thenReturn("Auto-generated payslip - First Half of the Month, Week 37");
        when(projection.getEmployeeCount()).thenReturn(5L);
        when(projection.getTotalGrossPay()).thenReturn(150000.0);
        when(projection.getTotalTaxAmount()).thenReturn(5000.0);
        when(projection.getTotalNetPay()).thenReturn(145000.0);
        when(projection.getStatus()).thenReturn("Generated");

        when(payrollRepository.findPayrollSummaries()).thenReturn(List.of(projection));

        Page<PayrollSummaryDTO> result = payrollService.getPayrollSummaries(0, 10, "First Half");

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getPayPeriodLabel()).isEqualTo("First Half of the Month, Week 37");

        Page<PayrollSummaryDTO> noMatch = payrollService.getPayrollSummaries(0, 10, "zzz");
        assertThat(noMatch.getTotalElements()).isZero();
    }

    @Test
    void testGetPayrollsByBatch() {
        Payroll payroll = samplePayroll(7L, "Ana Cruz");
        when(payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(
                LocalDate.of(2026, 8, 1), "Monthly")).thenReturn(List.of(payroll));

        List<Payroll> result = payrollService.getPayrollsByBatch(LocalDate.of(2026, 8, 1), "Monthly");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmployeeName()).isEqualTo("Ana Cruz");
        verify(payrollRepository).findByPaymentDateAndSalaryTypeOrderByIdDesc(
                LocalDate.of(2026, 8, 1), "Monthly");
    }

    @Test
    void testGetPayrollsByBatchNotFound() {
        when(payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(
                LocalDate.of(2026, 8, 1), "Monthly")).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class,
                () -> payrollService.getPayrollsByBatch(LocalDate.of(2026, 8, 1), "Monthly"));
    }

    @Test
    void testGetPayslipsForUser() {
        Payroll payroll = samplePayroll(9L, "Ana Cruz");
        payroll.setUserId(5L);
        payroll.setGrossPay(30000.0);
        payroll.setTaxAmount(1000.0);
        payroll.setNetPay(29000.0);

        when(payrollRepository.findByUserIdOrderByIdDesc(5L)).thenReturn(List.of(payroll));
        when(payrollRepository.findById(9L)).thenReturn(Optional.of(payroll));
        when(payrollLineItemRepository.findByPayrollIdOrderByIdAsc(9L)).thenReturn(List.of());

        List<PayslipDTO> result = payrollService.getPayslipsForUser(5L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserId()).isEqualTo(5L);
        assertThat(result.get(0).getEmployeeName()).isEqualTo("Ana Cruz");
        verify(payrollRepository).findByUserIdOrderByIdDesc(5L);
    }

    @Test
    void testGetPayslipsForUserEmpty() {
        when(payrollRepository.findByUserIdOrderByIdDesc(9L)).thenReturn(List.of());

        List<PayslipDTO> result = payrollService.getPayslipsForUser(9L);

        assertThat(result).isEmpty();
        verify(payrollRepository).findByUserIdOrderByIdDesc(9L);
    }

    @Test
    void testGeneratePayrollsDefersScaLoanPaymentUntilPublish() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);

        com.sms.main.people.entity.Loan master = new com.sms.main.people.entity.Loan();
        master.setId(7L);
        master.setEmployeeId(15L);
        master.setEmployeeName("Christopher Ferrer");
        master.setEmployeeNumber("26-002");
        master.setLoanAmount(10000.0);
        master.setAmountPaid(0.0);
        master.setRemainingBalance(10000.0);
        master.setInterestRate(0.03);
        master.setStatus("APPROVED");
        master.setCreatedAt(java.time.LocalDateTime.now().minusDays(1));

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(15L))
                .thenReturn(List.of(scaLoanDebitEntry(1000.0)));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(master));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SCA Loan".equals(item.getItemName()))
                .hasSize(1);
        assertThat(result.getPayslips().get(0).getLineItems().stream()
                .filter(item -> "SCA Loan".equals(item.getItemName()))
                .mapToDouble(item -> item.getAmount() == null ? 0.0 : item.getAmount()).sum())
                .isEqualTo(1000.0);

        verify(loanRepository, never()).saveAll(any());
        assertThat(master.getAmountPaid()).isEqualTo(0.0);
        assertThat(master.getRemainingBalance()).isEqualTo(10000.0);
    }

    @Test
    void doesNotDeductActiveLoanWithoutExplicitPayrollLoanEntry() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);
        Loan master = scaMasterLoan(19L, 10000.0);
        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(15L))
                .thenReturn(List.of());
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(master));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        assertThat(result.getPayslips().get(0).getNetPay()).isEqualTo(expectedMonthlyNet(employee));
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SCA Loan".equals(item.getItemName()))
                .isEmpty();
        verify(loanRepository, never()).saveAll(any());
    }

    @Test
    void doesNotDeductLoanEntryWithoutMatchingActiveLoan() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);
        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(15L))
                .thenReturn(List.of(scaLoanDebitEntry(1000.0)));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of());
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        assertThat(result.getPayslips().get(0).getNetPay()).isEqualTo(expectedMonthlyNet(employee));
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SCA Loan".equals(item.getItemName()))
                .isEmpty();
        verify(loanRepository, never()).saveAll(any());
    }

    @Test
    void publishingDraftWithoutLoanDeductionDoesNotCreateLoanPaymentRecord() {
        LocalDate paymentDate = LocalDate.of(2026, 9, 15);
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);
        Loan master = scaMasterLoan(20L, 10000.0);
        Payroll draft = draftFor(103L, 15L, "Christopher Ferrer", paymentDate, expectedMonthlyNet(employee));

        when(payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(paymentDate, "Monthly"))
                .thenReturn(List.of(draft));
        when(payrollLineItemRepository.findByPayrollIdOrderByIdAsc(103L)).thenReturn(List.of());
        when(userRepository.findById(15L)).thenReturn(Optional.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(15L)).thenReturn(List.of());
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(master));

        Map<String, Object> result = payrollService.publishPayrollBatch(paymentDate, "Monthly", false);

        assertThat(result.get("published")).isEqualTo(1);
        assertThat(master.getAmountPaid()).isZero();
        assertThat(master.getRemainingBalance()).isEqualTo(10000.0);
        verify(loanRepository, never()).saveAll(any());
    }

    @Test
    void testGeneratePayrollsIgnoresPaymentReceiptsForFutureDeductions() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);

        com.sms.main.people.entity.Loan receipt = new com.sms.main.people.entity.Loan();
        receipt.setId(9L);
        receipt.setEmployeeId(15L);
        receipt.setLoanAmount(10000.0);
        receipt.setAmountPaid(1000.0);
        receipt.setRemainingBalance(9000.0);
        receipt.setStatus("PAYMENT");

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(receipt));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SCA Loan".equals(item.getItemName()))
                .isEmpty();
        verify(loanRepository, never()).saveAll(any());
    }

    private com.sms.main.people.entity.EmployeePayrollEntry scaLoanDebitEntry(double amount) {
        com.sms.main.people.entity.EmployeePayrollEntry entry = new com.sms.main.people.entity.EmployeePayrollEntry();
        entry.setId(50L);
        entry.setUserId(15L);
        entry.setEntryName("SCA Loan");
        entry.setEntryType("DEBIT");
        entry.setAmount(amount);
        entry.setAppliesToPeriod("BOTH");
        entry.setActive(true);
        return entry;
    }

    private Loan scaMasterLoan(Long id, double remainingBalance) {
        Loan loan = new Loan();
        loan.setId(id);
        loan.setEmployeeId(15L);
        loan.setEmployeeName("Christopher Ferrer");
        loan.setEmployeeNumber("26-002");
        loan.setLoanAmount(remainingBalance);
        loan.setAmountPaid(0.0);
        loan.setRemainingBalance(remainingBalance);
        loan.setStatus("APPROVED");
        loan.setLoanType("SCA");
        return loan;
    }

    private com.sms.main.people.entity.EmployeePayrollEntry sssLoanDebitEntry(double amount) {
        return sssLoanDebitEntry(amount, "SSS Loan");
    }

    private com.sms.main.people.entity.EmployeePayrollEntry sssLoanDebitEntry(double amount, String entryName) {
        com.sms.main.people.entity.EmployeePayrollEntry entry = new com.sms.main.people.entity.EmployeePayrollEntry();
        entry.setId(51L);
        entry.setUserId(15L);
        entry.setEntryName(entryName);
        entry.setEntryType("DEBIT");
        entry.setAmount(amount);
        entry.setAppliesToPeriod("BOTH");
        entry.setActive(true);
        return entry;
    }

    private com.sms.main.people.entity.Loan sssMasterLoan(Long id, double loanAmount, double amountPaid, double remaining) {
        com.sms.main.people.entity.Loan loan = new com.sms.main.people.entity.Loan();
        loan.setId(id);
        loan.setEmployeeId(15L);
        loan.setEmployeeName("Christopher Ferrer");
        loan.setEmployeeNumber("26-002");
        loan.setLoanAmount(loanAmount);
        loan.setAmountPaid(amountPaid);
        loan.setRemainingBalance(remaining);
        loan.setInterestRate(0.0);
        loan.setStatus("APPROVED");
        loan.setLoanType("SSS");
        loan.setCreatedAt(java.time.LocalDateTime.now().minusDays(1));
        return loan;
    }

    @Test
    void testGeneratePayrollsCreatesSeparateSssCategoryDeductions() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);
        com.sms.main.people.entity.Loan salary = sssMasterLoan(21L, 500.0, 0.0, 500.0);
        salary.setLoanCategory("SALARY");
        com.sms.main.people.entity.Loan calamity = sssMasterLoan(22L, 600.0, 0.0, 600.0);
        calamity.setLoanCategory("CALAMITY");
        com.sms.main.people.entity.Loan emergency = sssMasterLoan(23L, 700.0, 0.0, 700.0);
        emergency.setLoanCategory("EMERGENCY");

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(15L))
                .thenReturn(List.of(
                        sssLoanDebitEntry(100.0, "SSS Salary Loan"),
                        sssLoanDebitEntry(200.0, "SSS Calamity Loan"),
                        sssLoanDebitEntry(300.0, "SSS Emergency Loan")));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(salary, calamity, emergency));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SSS Salary Loan".equals(item.getItemName()))
                .extracting(item -> item.getAmount())
                .containsExactly(100.0);
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SSS Calamity Loan".equals(item.getItemName()))
                .extracting(item -> item.getAmount())
                .containsExactly(200.0);
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SSS Emergency Loan".equals(item.getItemName()))
                .extracting(item -> item.getAmount())
                .containsExactly(300.0);
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SSS Loan".equals(item.getItemName()))
                .isEmpty();
    }

    @Test
    void testGeneratePayrollsDefersSssLoanPaymentUntilPublish() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);

        com.sms.main.people.entity.Loan master = sssMasterLoan(8L, 8000.0, 0.0, 8000.0);

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(15L))
                .thenReturn(List.of(sssLoanDebitEntry(500.0)));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(master));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SSS Loan".equals(item.getItemName()))
                .hasSize(1);
        assertThat(result.getPayslips().get(0).getLineItems().stream()
                .filter(item -> "SSS Loan".equals(item.getItemName()))
                .mapToDouble(item -> item.getAmount() == null ? 0.0 : item.getAmount()).sum())
                .isEqualTo(500.0);
        // The SSS deduction must not land on the SCA Loan line either.
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SCA Loan".equals(item.getItemName()))
                .isEmpty();

        verify(loanRepository, never()).saveAll(any());
        assertThat(master.getAmountPaid()).isEqualTo(0.0);
        assertThat(master.getRemainingBalance()).isEqualTo(8000.0);
    }

    @Test
    void testGeneratePayrollsKeepsScaAndSssDeductionsOnSeparateLines() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);

        com.sms.main.people.entity.Loan sca = new com.sms.main.people.entity.Loan();
        sca.setId(11L);
        sca.setEmployeeId(15L);
        sca.setLoanAmount(10000.0);
        sca.setAmountPaid(0.0);
        sca.setRemainingBalance(10000.0);
        sca.setInterestRate(0.0);
        sca.setStatus("APPROVED");
        sca.setLoanType("SCA");
        sca.setCreatedAt(java.time.LocalDateTime.now().minusDays(2));

        com.sms.main.people.entity.Loan sss = sssMasterLoan(12L, 8000.0, 0.0, 8000.0);

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(15L))
                .thenReturn(List.of(scaLoanDebitEntry(1000.0), sssLoanDebitEntry(500.0)));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(sss, sca));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        assertThat(result.getPayslips().get(0).getLineItems().stream()
                .filter(item -> "SCA Loan".equals(item.getItemName()))
                .mapToDouble(item -> item.getAmount() == null ? 0.0 : item.getAmount()).sum())
                .isEqualTo(1000.0);
        assertThat(result.getPayslips().get(0).getLineItems().stream()
                .filter(item -> "SSS Loan".equals(item.getItemName()))
                .mapToDouble(item -> item.getAmount() == null ? 0.0 : item.getAmount()).sum())
                .isEqualTo(500.0);
    }

    @Test
    void testGeneratePayrollsIgnoresSssPaymentReceiptsForFutureDeductions() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);

        com.sms.main.people.entity.Loan receipt = new com.sms.main.people.entity.Loan();
        receipt.setId(13L);
        receipt.setEmployeeId(15L);
        receipt.setLoanAmount(8000.0);
        receipt.setAmountPaid(500.0);
        receipt.setRemainingBalance(7500.0);
        receipt.setStatus("PAYMENT");
        receipt.setLoanType("SSS");

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(receipt));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SSS Loan".equals(item.getItemName()))
                .isEmpty();
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SCA Loan".equals(item.getItemName()))
                .isEmpty();
        verify(loanRepository, never()).saveAll(any());
    }

    private com.sms.main.people.entity.EmployeePayrollEntry peraaLoanDebitEntry(double amount) {
        com.sms.main.people.entity.EmployeePayrollEntry entry = new com.sms.main.people.entity.EmployeePayrollEntry();
        entry.setId(52L);
        entry.setUserId(15L);
        entry.setEntryName("Peraa Loan");
        entry.setEntryType("DEBIT");
        entry.setAmount(amount);
        entry.setAppliesToPeriod("BOTH");
        entry.setActive(true);
        return entry;
    }

    private com.sms.main.people.entity.Loan peraaMasterLoan(Long id, double loanAmount, double amountPaid, double remaining) {
        com.sms.main.people.entity.Loan loan = new com.sms.main.people.entity.Loan();
        loan.setId(id);
        loan.setEmployeeId(15L);
        loan.setEmployeeName("Christopher Ferrer");
        loan.setEmployeeNumber("26-002");
        loan.setLoanAmount(loanAmount);
        loan.setAmountPaid(amountPaid);
        loan.setRemainingBalance(remaining);
        loan.setInterestRate(0.0);
        loan.setStatus("APPROVED");
        loan.setLoanType("PERAA");
        loan.setCreatedAt(java.time.LocalDateTime.now().minusDays(1));
        return loan;
    }

    @Test
    void testGeneratePayrollsDefersPeraaLoanPaymentUntilPublish() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);

        com.sms.main.people.entity.Loan master = peraaMasterLoan(14L, 8000.0, 0.0, 8000.0);

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(15L))
                .thenReturn(List.of(peraaLoanDebitEntry(500.0)));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(master));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        // The deduction lands on the "Peraa Loan" line, not the SCA/SSS lines.
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "Peraa Loan".equals(item.getItemName()))
                .hasSize(1);
        assertThat(result.getPayslips().get(0).getLineItems().stream()
                .filter(item -> "Peraa Loan".equals(item.getItemName()))
                .mapToDouble(item -> item.getAmount() == null ? 0.0 : item.getAmount()).sum())
                .isEqualTo(500.0);
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SCA Loan".equals(item.getItemName()))
                .isEmpty();
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SSS Loan".equals(item.getItemName()))
                .isEmpty();

        verify(loanRepository, never()).saveAll(any());
        assertThat(master.getAmountPaid()).isEqualTo(0.0);
        assertThat(master.getRemainingBalance()).isEqualTo(8000.0);
    }

    @Test
    void testGeneratePayrollsKeepsScaSssAndPeraaDeductionsOnSeparateLines() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);

        com.sms.main.people.entity.Loan sca = new com.sms.main.people.entity.Loan();
        sca.setId(11L);
        sca.setEmployeeId(15L);
        sca.setLoanAmount(10000.0);
        sca.setAmountPaid(0.0);
        sca.setRemainingBalance(10000.0);
        sca.setInterestRate(0.0);
        sca.setStatus("APPROVED");
        sca.setLoanType("SCA");
        sca.setCreatedAt(java.time.LocalDateTime.now().minusDays(3));

        com.sms.main.people.entity.Loan sss = sssMasterLoan(12L, 8000.0, 0.0, 8000.0);
        com.sms.main.people.entity.Loan peraa = peraaMasterLoan(15L, 5000.0, 0.0, 5000.0);

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(15L))
                .thenReturn(List.of(scaLoanDebitEntry(1000.0), sssLoanDebitEntry(500.0), peraaLoanDebitEntry(300.0)));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(sss, peraa, sca));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        assertThat(result.getPayslips().get(0).getLineItems().stream()
                .filter(item -> "SCA Loan".equals(item.getItemName()))
                .mapToDouble(item -> item.getAmount() == null ? 0.0 : item.getAmount()).sum())
                .isEqualTo(1000.0);
        assertThat(result.getPayslips().get(0).getLineItems().stream()
                .filter(item -> "SSS Loan".equals(item.getItemName()))
                .mapToDouble(item -> item.getAmount() == null ? 0.0 : item.getAmount()).sum())
                .isEqualTo(500.0);
        assertThat(result.getPayslips().get(0).getLineItems().stream()
                .filter(item -> "Peraa Loan".equals(item.getItemName()))
                .mapToDouble(item -> item.getAmount() == null ? 0.0 : item.getAmount()).sum())
                .isEqualTo(300.0);
    }

    @Test
    void testGeneratePayrollsIgnoresPeraaPaymentReceiptsForFutureDeductions() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);

        com.sms.main.people.entity.Loan receipt = new com.sms.main.people.entity.Loan();
        receipt.setId(16L);
        receipt.setEmployeeId(15L);
        receipt.setLoanAmount(8000.0);
        receipt.setAmountPaid(500.0);
        receipt.setRemainingBalance(7500.0);
        receipt.setStatus("PAYMENT");
        receipt.setLoanType("PERAA");

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(receipt));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "Peraa Loan".equals(item.getItemName()))
                .isEmpty();
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SCA Loan".equals(item.getItemName()))
                .isEmpty();
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SSS Loan".equals(item.getItemName()))
                .isEmpty();
        verify(loanRepository, never()).saveAll(any());
    }

    private com.sms.main.people.entity.EmployeePayrollEntry pagibigLoanDebitEntry(double amount) {
        return pagibigLoanDebitEntry(amount, "Pag-ibig Loan");
    }

    private com.sms.main.people.entity.EmployeePayrollEntry pagibigLoanDebitEntry(double amount, String entryName) {
        com.sms.main.people.entity.EmployeePayrollEntry entry = new com.sms.main.people.entity.EmployeePayrollEntry();
        entry.setId(53L);
        entry.setUserId(15L);
        entry.setEntryName(entryName);
        entry.setEntryType("DEBIT");
        entry.setAmount(amount);
        entry.setAppliesToPeriod("BOTH");
        entry.setActive(true);
        return entry;
    }

    private com.sms.main.people.entity.Loan pagibigMasterLoan(Long id, double loanAmount, double amountPaid, double remaining) {
        com.sms.main.people.entity.Loan loan = new com.sms.main.people.entity.Loan();
        loan.setId(id);
        loan.setEmployeeId(15L);
        loan.setEmployeeName("Christopher Ferrer");
        loan.setEmployeeNumber("26-002");
        loan.setLoanAmount(loanAmount);
        loan.setAmountPaid(amountPaid);
        loan.setRemainingBalance(remaining);
        loan.setInterestRate(0.0);
        loan.setStatus("APPROVED");
        loan.setLoanType("PAGIBIG");
        loan.setCreatedAt(java.time.LocalDateTime.now().minusDays(1));
        return loan;
    }

    @Test
    void testGeneratePayrollsCreatesSeparatePagibigCategoryDeductions() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);
        Loan salary = pagibigMasterLoan(41L, 500.0, 0.0, 500.0);
        salary.setLoanCategory("SALARY");
        Loan calamity = pagibigMasterLoan(42L, 700.0, 0.0, 700.0);
        calamity.setLoanCategory("CALAMITY");

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(15L))
                .thenReturn(List.of(
                        pagibigLoanDebitEntry(100.0, "Pag-ibig Salary Loan"),
                        pagibigLoanDebitEntry(200.0, "Pag-ibig Calamity Loan")));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(salary, calamity));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "Pag-ibig Salary Loan".equals(item.getItemName()))
                .extracting(item -> item.getAmount())
                .containsExactly(100.0);
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "Pag-ibig Calamity Loan".equals(item.getItemName()))
                .extracting(item -> item.getAmount())
                .containsExactly(200.0);
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "Pag-ibig Loan".equals(item.getItemName()))
                .isEmpty();
    }

    @Test
    void testGeneratePayrollsDefersPagibigLoanPaymentUntilPublish() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);

        com.sms.main.people.entity.Loan master = pagibigMasterLoan(17L, 8000.0, 0.0, 8000.0);

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(employeePayrollEntryRepository.findByUserIdAndActiveTrueOrderByIdDesc(15L))
                .thenReturn(List.of(pagibigLoanDebitEntry(500.0)));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(master));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips()).hasSize(1);
        // The deduction lands on the "Pag-ibig Loan" line, not the SCA/SSS/Peraa lines.
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "Pag-ibig Loan".equals(item.getItemName()))
                .hasSize(1);
        assertThat(result.getPayslips().get(0).getLineItems().stream()
                .filter(item -> "Pag-ibig Loan".equals(item.getItemName()))
                .mapToDouble(item -> item.getAmount() == null ? 0.0 : item.getAmount()).sum())
                .isEqualTo(500.0);
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SCA Loan".equals(item.getItemName()))
                .isEmpty();
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SSS Loan".equals(item.getItemName()))
                .isEmpty();
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "Peraa Loan".equals(item.getItemName()))
                .isEmpty();

        verify(loanRepository, never()).saveAll(any());
        assertThat(master.getAmountPaid()).isEqualTo(0.0);
        assertThat(master.getRemainingBalance()).isEqualTo(8000.0);
    }

    @Test
    void testGeneratePayrollsIgnoresPagibigPaymentReceiptsForFutureDeductions() {
        User employee = eligibleEmployee(15L, "Christopher", "Ferrer", 30000.0, 0.0);

        com.sms.main.people.entity.Loan receipt = new com.sms.main.people.entity.Loan();
        receipt.setId(18L);
        receipt.setEmployeeId(15L);
        receipt.setLoanAmount(8000.0);
        receipt.setAmountPaid(500.0);
        receipt.setRemainingBalance(7500.0);
        receipt.setStatus("PAYMENT");
        receipt.setLoanType("PAGIBIG");

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setEmployeeIds(List.of(15L));
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 10, 6));

        when(userRepository.findByIdInAndRoleInAndStatusIgnoreCase(any(), any(), any()))
                .thenReturn(List.of(employee));
        when(loanRepository.findByEmployeeId(15L)).thenReturn(List.of(receipt));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollDraftResultDTO result = payrollService.generatePayrolls(request);

        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "Pag-ibig Loan".equals(item.getItemName()))
                .isEmpty();
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SCA Loan".equals(item.getItemName()))
                .isEmpty();
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "SSS Loan".equals(item.getItemName()))
                .isEmpty();
        assertThat(result.getPayslips().get(0).getLineItems())
                .filteredOn(item -> "Peraa Loan".equals(item.getItemName()))
                .isEmpty();
        verify(loanRepository, never()).saveAll(any());
    }

    @Test
    void testDeletePayrollBatch() {
        Payroll payroll = samplePayroll(7L, "Ana Cruz");
        when(payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(
                LocalDate.of(2026, 8, 1), "Monthly")).thenReturn(List.of(payroll));

        payrollService.deletePayrollBatch(LocalDate.of(2026, 8, 1), "Monthly");

        verify(payrollLineItemRepository).deleteByPayrollIdIn(any());
        verify(payrollRepository).deleteAll(any());
    }

    @Test
    void testDeletePayrollBatchNotFound() {
        when(payrollRepository.findByPaymentDateAndSalaryTypeOrderByIdDesc(
                LocalDate.of(2026, 8, 1), "Monthly")).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class,
                () -> payrollService.deletePayrollBatch(LocalDate.of(2026, 8, 1), "Monthly"));
        verify(payrollLineItemRepository, never()).deleteByPayrollIdIn(any());
        verify(payrollRepository, never()).deleteAll(any());
    }
}