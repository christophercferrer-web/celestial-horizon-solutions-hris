package com.sms.main.finance.service;

import com.sms.main.academics.entity.Grade;
import com.sms.main.finance.dto.StudentFeeDTO;
import com.sms.main.finance.entity.Payment;
import com.sms.main.finance.entity.PaymentMonth;
import com.sms.main.finance.entity.PaymentOrder;
import com.sms.main.finance.entity.StudentFee;
import com.sms.main.finance.entity.TuitionFee;
import com.sms.main.finance.repository.StudentFeeRepository;
import com.sms.main.finance.repository.TuitionFeeRepository;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import com.sms.main.inventory.entity.Book;
import com.sms.main.shared.service.EmailService;
import com.sms.main.students.entity.EnrollmentStatus;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class StudentFeeServiceTest {

    @Mock
    private StudentFeeRepository feeRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private TuitionFeeRepository tuitionFeeRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private StudentFeeService studentFeeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(studentFeeService, "enableEmail", false);
    }

    private Student createStudent(String lrn, String firstName, String lastName, EnrollmentStatus status) {
        Student s = new Student();
        s.setLrn(lrn);
        s.setFirstName(firstName);
        s.setLastName(lastName);
        s.setStatus(status);
        s.setUserKey("user123"); // <-- important!
        s.setStudentNumber("26001"); // optional but good to set
        s.setGender("Female");       // optional but good to set
        return s;
    }

    @Test
    void testSaveFeeTuitionFee() {
        Student student = createStudent("LRN001", "Alice", "Smith", EnrollmentStatus.CREATED);
        student.setSection("COLLINS");
        StudentFee fee = new StudentFee();
        fee.setFeeType("Tuition Fee");
        fee.setLevel("Grade 1");
        fee.setFrequency("Monthly");
        fee.setPaymentMethod("Cash");
        fee.setLrn("LRN001"); // ✅ important

        TuitionFee tuition = new TuitionFee();
        tuition.setLevel("Grade 1");
        tuition.setFrequency("Monthly");
        tuition.setPayableAmount(1000.0);
        tuition.setInstallmentAmount(500.0);
        tuition.setTotalAmount(1500.0);

        User mockUser = new User();
        mockUser.setUserKey("user123");
        mockUser.setEmail("alice@example.com");
        mockUser.setFirstName("Alice");
        mockUser.setLastName("Smith");

        when(userRepository.findByUserKey("user123"))
            .thenReturn(Optional.of(mockUser));

        when(userRepository.findByUserKey(anyString()))
            .thenReturn(Optional.of(mockUser));

        when(tuitionFeeRepository.findByLevelAndFrequency("Grade 1", "Monthly"))
                .thenReturn(Optional.of(tuition));
        when(studentRepository.findByLrn("LRN001")).thenReturn(Optional.of(student));
        when(feeRepository.existsBySoaNumber(anyString())).thenReturn(false);
        when(feeRepository.save(any(StudentFee.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentFee saved = studentFeeService.saveFee(fee, "user123", "Alice Smith", "1234567890", "alice@example.com", "Female");

        assertThat(saved.getTotalAmount()).isEqualTo(1500.0);
        assertThat(saved.getInstallmentAmount()).isEqualTo(500.0);
        assertThat(saved.getPayableAmount()).isEqualTo(1000.0);
        assertThat(saved.getSoaNumber()).startsWith("SOA-");
        assertThat(saved.getSection()).isEqualTo("COLLINS");
        assertThat(student.getStatus()).isEqualTo(EnrollmentStatus.PENDING);

        verify(studentRepository).save(student);
        verify(feeRepository).save(fee);
    }

        @Test
        void cashBasisUsesAnnualRateAndKeepsCashBasisFrequency() {
        Student student = createStudent("LRN-CASH", "Cash", "Student", EnrollmentStatus.CREATED);
        StudentFee fee = new StudentFee();
        fee.setFeeType("Tuition Fee");
        fee.setLevel("Grade 1");
        fee.setFrequency("Cash-Basis");
        fee.setLrn("LRN-CASH");

        TuitionFee annualTuition = new TuitionFee();
        annualTuition.setPayableAmount(9000.0);
        annualTuition.setInstallmentAmount(9000.0);
        annualTuition.setTotalAmount(9000.0);

        User user = new User();
        user.setEmail("cash@example.com");

        when(tuitionFeeRepository.findByLevelAndFrequency("Grade 1", "Cash-Basis"))
            .thenReturn(Optional.empty());
        when(tuitionFeeRepository.findByLevelAndFrequency("Grade 1", "Annually"))
            .thenReturn(Optional.of(annualTuition));
        when(studentRepository.findByLrn("LRN-CASH")).thenReturn(Optional.of(student));
        when(userRepository.findByUserKey("user123")).thenReturn(Optional.of(user));
        when(feeRepository.existsBySoaNumber(anyString())).thenReturn(false);
        when(feeRepository.save(any(StudentFee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentFee saved = studentFeeService.saveFee(
            fee, "user123", "Cash Student", "1234567890", "cash@example.com", "Female");

        assertThat(saved.getFrequency()).isEqualTo("Cash-Basis");
        assertThat(saved.getPayableAmount()).isEqualTo(9000.0);
        assertThat(saved.getTotalAmount()).isEqualTo(9000.0);
        }

    @Test
    void testSaveFeeOtherType() {
        Student student = createStudent("LRN002", "Bob", "Jones", EnrollmentStatus.CREATED);
        StudentFee fee = new StudentFee();
        fee.setFeeType("Misc Fee");
        fee.setLevel("Grade 2");
        fee.setFrequency("Annual");
        fee.setPayableAmount(2000.0);
        fee.setLrn("LRN002"); // ✅ important

        when(studentRepository.findByLrn("LRN002")).thenReturn(Optional.of(student));
        when(feeRepository.existsBySoaNumber(anyString())).thenReturn(false);
        when(feeRepository.save(any(StudentFee.class))).thenAnswer(inv -> inv.getArgument(0));

        User mockUser = new User();
        mockUser.setUserKey("user456");
        mockUser.setEmail("bob@example.com");
        mockUser.setFirstName("Bob");
        mockUser.setLastName("Jones");

        when(userRepository.findByUserKey("user456"))
            .thenReturn(Optional.of(mockUser));

        when(userRepository.findByUserKey(anyString()))
            .thenReturn(Optional.of(mockUser));

        StudentFee saved = studentFeeService.saveFee(fee, "user456", "Bob Jones", "9876543210", "bob@example.com", "Male");

        assertThat(saved.getTotalAmount()).isEqualTo(2000.0);
        assertThat(saved.getSoaNumber()).startsWith("SOA-");
        assertThat(student.getStatus()).isEqualTo(EnrollmentStatus.PENDING);

        verify(studentRepository).save(student);
        verify(feeRepository).save(fee);
    }

    @Test
    void testUpdateInvoiceNumberBySoaNumber() {
        StudentFee fee = new StudentFee();
        fee.setSoaNumber("SOA-001");
        fee.setLrn("LRN001");
        fee.setCustomerName("John Doe");
        fee.setLevel("Grade 10");
        fee.setFeeType("Tuition Fee");
        fee.setFrequency("Monthly");
        fee.setParticulars("Tuition Fee|10");
        fee.setCustomerGender("Male");
        fee.setCustomerContact("09123456789"); // ✅ set explicitly
        fee.setStudentNumber("123456789012");  // ✅ set explicitly
        Student student = createStudent("LRN001", "John", "Doe", EnrollmentStatus.ENROLLED);

        when(feeRepository.findBySoaNumber("SOA-001")).thenReturn(Optional.of(fee));
        when(studentRepository.findByLrn("LRN001")).thenReturn(Optional.of(student));
        when(feeRepository.save(fee)).thenReturn(fee);

        Optional<StudentFeeDTO> result = studentFeeService.updateInvoiceNumberBySoaNumber(
            "SOA-001", "INV-NEW", LocalDate.now(), "Grade 3", "COLLINS");

        assertThat(result).isPresent();
        StudentFeeDTO dto = result.get();
        assertThat(dto.soaNumber).isEqualTo("SOA-001");
        assertThat(dto.invoiceNumber).isEqualTo("INV-NEW");
        assertThat(dto.customerName).isEqualTo("John Doe");
        assertThat(dto.customerContact).isEqualTo("09123456789");
        assertThat(dto.studentNumber).isEqualTo("123456789012");
        assertThat(dto.level).isEqualTo("Grade 3");
        assertThat(dto.section).isEqualTo("COLLINS");
        assertThat(student.getLevel()).isEqualTo("Grade 3");
        assertThat(student.getSection()).isEqualTo("COLLINS");

        verify(feeRepository).findBySoaNumber("SOA-001");
        verify(feeRepository).save(fee);
        verify(studentRepository).save(student);
    }

    @Test
    void getFeeBySoaIncludesLevelAndSection() {
        StudentFee fee = new StudentFee();
        fee.setSoaNumber("SOA-001");
        fee.setLrn("LRN001");
        fee.setLevel("Grade 6");
        Student student = createStudent("LRN001", "John", "Doe", EnrollmentStatus.ENROLLED);
        student.setSection("JUPITER");
        when(feeRepository.findBySoaNumber("SOA-001")).thenReturn(Optional.of(fee));
        when(studentRepository.findByLrn("LRN001")).thenReturn(Optional.of(student));

        Optional<StudentFeeDTO> result = studentFeeService.getFeeBySOA("SOA-001");

        assertThat(result).isPresent();
        assertThat(result.get().level).isEqualTo("Grade 6");
        assertThat(result.get().section).isEqualTo("JUPITER");
    }

    @Test
    void testUpdateInvoiceNumberBySoaNumber_NotFound() {
        // Arrange
        when(feeRepository.findBySoaNumber("SOA-999")).thenReturn(Optional.empty());

        // Act
        Optional<StudentFeeDTO> result = studentFeeService.updateInvoiceNumberBySoaNumber(
            "SOA-999", "INV-NEW", LocalDate.now(), "Grade 3", "COLLINS");

        // Assert
        assertThat(result).isEmpty();
        verify(feeRepository).findBySoaNumber("SOA-999");
        verify(feeRepository, never()).save(any(StudentFee.class));
    }

    @Test
    void monthlyReminderForAugustUsesOneInstallmentWithoutPenalty() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Jul, LocalDate.of(2026, 7, 15), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Aug", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(500.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isZero();
    }

    @Test
    void monthlyReminderForAugustIsNotExtractedWhenAugustWasPaid() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 20), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Aug", List.of(fee));

        assertThat(reminders).isEmpty();
    }

    @Test
    void monthlyReminderForAugustIsNotExtractedWhenALaterMonthWasPaid() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Sep, LocalDate.of(2026, 9, 1), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Aug", List.of(fee));

        assertThat(reminders).isEmpty();
    }

    @Test
    void monthlyReminderWithCommaDelimitedMonthsIsNotExtractedWhenLatestMonthWasPaid() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Sep, LocalDate.of(2026, 9, 1), "INV-001");

        // "Aug,Sep" resolves to Sep, the latest month in the August-July cycle.
        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Aug,Sep", List.of(fee));

        assertThat(reminders).isEmpty();
    }

    @Test
    void monthlyReminderWithCommaDelimitedMonthsUsesTheLatestUnpaidMonth() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 1), "INV-001");

        // August is paid but September is not, so one installment is still due.
        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Aug,Sep", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(500.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isZero();
    }

    @Test
    void monthlyReminderPicksTheLatestMonthByCycleOrderNotCalendarOrder() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 1), "INV-001");

        // Within the Aug-Jul cycle June and July come after August, so the latest
        // month here is July - not August. August is already paid, so the account
        // is still behind and a reminder is produced.
        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Jun,Jul,Aug", List.of(fee));

        assertThat(reminders).hasSize(1);
        // July sits at index 11 of the cycle and August at index 0, so 11 - 0 = 11
        // installments are outstanding.
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(5500.0);
    }

    @Test
    void monthlyReminderIgnoresUnreadableMonthsInTheList() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 20), "INV-001");

        // The unreadable token is dropped and August is still validated as usual.
        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Notamonth,Aug", List.of(fee));

        assertThat(reminders).isEmpty();
    }

    @Test
    void monthlyReminderReturnsAllFeesWhenNoMonthInTheListIsReadable() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 20), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Notamonth,Nope", List.of(fee));

        assertThat(reminders).hasSize(1);
    }

    @Test
    void monthlyReminderForSeptemberDoublesAmountWhenAugustWasNotPaid() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 1), "");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Sep", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(1000.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(20.0);
    }

    @Test
    void monthlyReminderForSeptemberUsesOneInstallmentWhenAugustWasPaid() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 20), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Sep", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(500.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isZero();
    }

    @Test
    void monthlyReminderForOctoberUsesThreeInstallmentsWhenNothingWasPaidSinceAugust() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Jul, LocalDate.of(2026, 7, 15), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Oct", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(1500.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(40.0);
    }

    @Test
    void monthlyReminderForOctoberUsesTwoInstallmentsWhenAugustWasLastPaid() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 20), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Oct", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(1000.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(20.0);
    }

    @Test
    void monthlyReminderForOctoberUsesStoredPaymentMonthInsteadOfLatestPaymentDate() {
        StudentFee february = monthlyFee("26001", PaymentMonth.Feb, LocalDate.of(2026, 2, 4), "INV-001");
        february.setInstallmentAmount(500.0);
        StudentFee may = monthlyFee("26001", PaymentMonth.May, LocalDate.of(2026, 5, 16), "INV-002");
        may.setInstallmentAmount(7880.0);
        StudentFee august = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 9, 14), "INV-003");
        august.setInstallmentAmount(3850.0);

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees(
                "Oct", List.of(february, may, august));

        assertThat(reminders).containsExactly(august);
        assertThat(august.getInstallmentAmount()).isEqualTo(7700.0);
        assertThat(august.getPenaltyAmount()).isEqualTo(20.0);
    }

    @Test
    void monthlyReminderForOctoberUsesOneInstallmentWhenSeptemberWasLastPaid() {
        StudentFee august = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 20), "INV-001");
        StudentFee september = monthlyFee("26001", PaymentMonth.Sep, LocalDate.of(2026, 9, 20), "INV-002");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Oct", List.of(august, september));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(500.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isZero();
    }

    @Test
    void monthlyReminderForOctoberIsNotExtractedWhenOctoberWasPaidOnAStatementIssuedInJuly() {
        // Billed before the August cycle start, but the stored payment month is
        // October, so October is settled and must not be chased.
        StudentFee fee = monthlyFee("26001", PaymentMonth.Oct, LocalDate.of(2026, 7, 20), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Oct", List.of(fee));

        assertThat(reminders).isEmpty();
    }

    @Test
    void monthlyReminderForOctoberIsNotExtractedWhenNovemberWasPaidOnAStatementIssuedInJuly() {
        // Paid a month ahead of the reminder being generated; the stored payment
        // month wins over the earlier statement date.
        StudentFee fee = monthlyFee("26001", PaymentMonth.Nov, LocalDate.of(2026, 7, 20), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Oct", List.of(fee));

        assertThat(reminders).isEmpty();
    }

    @Test
    void monthlyReminderForOctoberIsNotGeneratedWhenMarchOfTheNextYearWasPaid() {
        // The statement is dated 2026 but the payment month is March 2027. March
        // falls after October, so the student has already paid ahead and no
        // October reminder should be produced.
        StudentFee fee = monthlyFee("26001", PaymentMonth.Mar, LocalDate.of(2026, 10, 5), "INV-001");
        fee.setPaymentYear("2027");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Oct", List.of(fee));

        assertThat(reminders).isEmpty();
    }

    @Test
    void monthlyReminderForOctoberIsStillGeneratedWhenMarchOfTheSameYearWasPaid() {
        // Same payment month, but belonging to the earlier 2026 cycle. March 2026
        // sits before the August cycle start, so it settles nothing and October
        // still owes all three installments, exactly as for a prior-cycle July
        // payment.
        StudentFee fee = monthlyFee("26001", PaymentMonth.Mar, LocalDate.of(2026, 3, 5), "INV-001");
        fee.setPaymentYear("2026");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Oct", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(1500.0);
    }

    @Test
    void monthlyReminderFallsBackToTheStatementYearWhenPaymentYearIsMissing() {
        // Legacy rows have no payment year; the statement's own year is used so
        // November 2026 still settles October's reminder.
        StudentFee fee = monthlyFee("26001", PaymentMonth.Nov, LocalDate.of(2026, 7, 20), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Oct", List.of(fee));

        assertThat(reminders).isEmpty();
    }

    @Test
    void monthlyReminderFallsBackToTheStatementYearWhenPaymentYearIsNotANumber() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Nov, LocalDate.of(2026, 7, 20), "INV-001");
        fee.setPaymentYear("not-a-year");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Oct", List.of(fee));

        assertThat(reminders).isEmpty();
    }

    @Test
    void monthlyReminderForOctoberStillChasesWhenThePriorCycleJulyPaymentIsTheOnlyRecord() {
        // July sits in the previous cycle, so it settles nothing here and October
        // still owes three installments (Aug, Sep, Oct) plus accumulated penalty.
        StudentFee fee = monthlyFee("26001", PaymentMonth.Jul, LocalDate.of(2026, 7, 15), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Oct", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(1500.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(40.0);
    }

    @Test
    void semiAnnualReminderReturnsOneReminderPerStudent() {
        StudentFee first = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 1), "INV-001");
        first.setFrequency("Semi-Annually");
        StudentFee latest = monthlyFee("26001", PaymentMonth.Nov, LocalDate.of(2026, 11, 1), "");
        latest.setFrequency("Semi-Annually");

        List<StudentFee> reminders = studentFeeService.getSemiAnnualFilteredFees("Nov", List.of(first, latest));

        assertThat(reminders).containsExactly(latest);
    }

    @Test
    void semiAnnualReminderForNovemberHasNoPenalty() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Sep, LocalDate.of(2026, 9, 1), "INV-001");
        fee.setFrequency("Semi-Annually");

        List<StudentFee> reminders = studentFeeService.getSemiAnnualFilteredFees("Nov", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getPenaltyAmount()).isZero();
    }

    @Test
    void semiAnnualReminderForDecemberChargesOneMonthOfPenalty() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Sep, LocalDate.of(2026, 9, 1), "INV-001");
        fee.setFrequency("Semi-Annually");

        List<StudentFee> reminders = studentFeeService.getSemiAnnualFilteredFees("Dec", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(60.0);
    }

    @Test
    void semiAnnualReminderForJanuaryAccumulatesTwoMonthsOfPenalty() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Sep, LocalDate.of(2026, 9, 1), "INV-001");
        fee.setFrequency("Semi-Annually");

        List<StudentFee> reminders = studentFeeService.getSemiAnnualFilteredFees("Jan", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(120.0);
    }

    @Test
    void semiAnnualReminderForMarchAccumulatesFourMonthsOfPenalty() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Sep, LocalDate.of(2026, 9, 1), "INV-001");
        fee.setFrequency("Semi-Annually");

        List<StudentFee> reminders = studentFeeService.getSemiAnnualFilteredFees("Mar", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(240.0);
    }

    @Test
    void quarterlyReminderForSeptemberUsesOneInstallmentWithoutPenalty() {
        StudentFee fee = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");

        List<StudentFee> reminders = studentFeeService.getQuarterlyFilteredFees("Sep", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(1500.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isZero();
    }

    @Test
    void quarterlyReminderForDecemberDoublesAmountWhenNothingWasPaidSinceSeptember() {
        StudentFee fee = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");

        List<StudentFee> reminders = studentFeeService.getQuarterlyFilteredFees("Dec", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(3000.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(90.0);
    }

    @Test
    void quarterlyReminderForFebruaryTriplesAmountWhenNothingWasPaidSinceSeptember() {
        StudentFee fee = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");

        List<StudentFee> reminders = studentFeeService.getQuarterlyFilteredFees("Feb", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(4500.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(150.0);
    }

    @Test
    void quarterlyReminderForFebruaryUsesOneInstallmentWhenPaidFromOctoberThroughJanuary() {
        StudentFee previous = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");
        StudentFee paid = quarterlyFee("26001", LocalDate.of(2027, 1, 15), "INV-002");

        List<StudentFee> reminders = studentFeeService.getQuarterlyFilteredFees("Feb", List.of(previous, paid));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(1500.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isZero();
    }

    @Test
    void monthlyReminderForDecemberDoublesAmountDueWhenUnpaidSinceSeptember() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 20), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Dec", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(2000.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(60.0);
    }

    @Test
    void quarterlyReminderForOctoberChasesUnpaidSeptemberWithAccumulatedPenalty() {
        StudentFee fee = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");

        List<StudentFee> reminders = studentFeeService.getQuarterlyFilteredFees("Oct", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(1500.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(30.0);
    }

    @Test
    void quarterlyReminderForNovemberAccumulatesPenaltyPerUnpaidMonth() {
        StudentFee fee = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");

        List<StudentFee> reminders = studentFeeService.getQuarterlyFilteredFees("Nov", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(1500.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(60.0);
    }

    @Test
    void quarterlyReminderForOctoberReturnsNothingWhenSeptemberWasPaid() {
        StudentFee enrollment = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");
        StudentFee september = quarterlyFee("26001", LocalDate.of(2026, 9, 20), "INV-002");

        List<StudentFee> reminders = studentFeeService.getQuarterlyFilteredFees("Oct", List.of(enrollment, september));

        assertThat(reminders).isEmpty();
    }

    @Test
    void quarterlyReminderForDecemberUsesOneInstallmentWhenSeptemberWasPaid() {
        StudentFee enrollment = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");
        StudentFee september = quarterlyFee("26001", LocalDate.of(2026, 9, 20), "INV-002");

        List<StudentFee> reminders = studentFeeService.getQuarterlyFilteredFees("Dec", List.of(enrollment, september));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getInstallmentAmount()).isEqualTo(1500.0);
        assertThat(reminders.get(0).getPenaltyAmount()).isZero();
    }

    @Test
    void quarterlyReminderForAugustIsDisabledBeforeSeptember() {
        StudentFee fee = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");

        List<StudentFee> reminders = studentFeeService.getQuarterlyFilteredFees("Aug", List.of(fee));

        assertThat(reminders).isEmpty();
    }

    @Test
    void reminderPrefersFullNameFromStudentRecord() {
        Student student = createStudent("LRN001", "Alice", "Smith", EnrollmentStatus.CREATED);
        student.setMiddleName("Bea");
        when(studentRepository.findByLrn("LRN001")).thenReturn(Optional.of(student));

        StudentFee fee = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 20), "INV-001");
        fee.setLrn("LRN001");
        fee.setStudentName("Ali Smi");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Sep", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getStudentName()).isEqualTo("Smith, Alice");
    }

    @Test
    void reminderKeepsSnapshotNameWhenStudentCannotBeResolved() {
        StudentFee fee = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 20), "INV-001");

        List<StudentFee> reminders = studentFeeService.getMonthlyFilteredFees("Sep", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getStudentName()).isEqualTo("Student 26001");
    }

    @Test
    void quarterlyReminderForSecondQuarterWindowIsEmptyWhenSecondInstallmentWasPaid() {
        StudentFee firstFeb = quarterlyFee("26001", LocalDate.of(2026, 2, 3), "INV-001");
        firstFeb.setPaymentOrder(PaymentOrder.FIRST);
        StudentFee firstMar = quarterlyFee("26001", LocalDate.of(2026, 3, 10), "INV-002");
        firstMar.setPaymentOrder(PaymentOrder.FIRST);
        StudentFee secondAug = quarterlyFee("26001", LocalDate.of(2026, 8, 12), "INV-003");
        secondAug.setPaymentOrder(PaymentOrder.SECOND);

        List<StudentFee> fees = List.of(firstFeb, firstMar, secondAug);

        assertThat(studentFeeService.getQuarterlyFilteredFees("Sep", fees)).isEmpty();
        assertThat(studentFeeService.getQuarterlyFilteredFees("Oct", fees)).isEmpty();
        assertThat(studentFeeService.getQuarterlyFilteredFees("Nov", fees)).isEmpty();
    }

    @Test
    void quarterlyReminderForSecondQuarterWindowIsEmptyWhenAnyPaymentOrderIsLaterThanSecond() {
        StudentFee enrollment = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");
        enrollment.setPaymentOrder(PaymentOrder.FIRST);
        StudentFee third = quarterlyFee("26001", LocalDate.of(2026, 8, 20), "INV-002");
        third.setPaymentOrder(PaymentOrder.THIRD);

        List<StudentFee> reminders = studentFeeService.getQuarterlyFilteredFees(
            "Oct", List.of(enrollment, third));

        assertThat(reminders).isEmpty();
    }

    @Test
    void quarterlyReminderForOctoberStillExtractsWhenOnlyFirstInstallmentWasPaid() {
        StudentFee fee = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");
        fee.setPaymentOrder(PaymentOrder.FIRST);

        List<StudentFee> reminders = studentFeeService.getQuarterlyFilteredFees("Oct", List.of(fee));

        assertThat(reminders).hasSize(1);
    }

    @Test
    void quarterlyReminderForSecondQuarterWindowIsEmptyWhenSecondExistsButLatestRecordIsFirst() {
        // User-reported rare scenario: a SECOND sits between older/newer FIRST
        // records, so "latest payment order" alone would see FIRST and extract.
        StudentFee firstJun = quarterlyFee("26001", LocalDate.of(2026, 6, 8), "INV-001");
        firstJun.setPaymentOrder(PaymentOrder.FIRST);
        StudentFee secondJun = quarterlyFee("26001", LocalDate.of(2026, 6, 8), "INV-002");
        secondJun.setPaymentOrder(PaymentOrder.SECOND);
        StudentFee firstSep = quarterlyFee("26001", LocalDate.of(2026, 9, 16), "INV-003");
        firstSep.setPaymentOrder(PaymentOrder.FIRST);

        List<StudentFee> fees = List.of(firstJun, secondJun, firstSep);

        assertThat(studentFeeService.getQuarterlyFilteredFees("Sep", fees)).isEmpty();
        assertThat(studentFeeService.getQuarterlyFilteredFees("Oct", fees)).isEmpty();
        assertThat(studentFeeService.getQuarterlyFilteredFees("Nov", fees)).isEmpty();
    }

    @Test
    void quarterlyReminderForSecondQuarterWindowIsEmptyWhenSecondIsOutOfCycleAndNotLatest() {
        // Same-date FIRST/SECOND pair from June with no in-cycle payment at all:
        // the date-window logic alone would still extract, only the "any SECOND"
        // rule settles it.
        StudentFee firstJun = quarterlyFee("26001", LocalDate.of(2026, 6, 8), "INV-001");
        firstJun.setPaymentOrder(PaymentOrder.FIRST);
        StudentFee secondJun = quarterlyFee("26001", LocalDate.of(2026, 6, 8), "INV-002");
        secondJun.setPaymentOrder(PaymentOrder.SECOND);

        List<StudentFee> fees = List.of(firstJun, secondJun);

        assertThat(studentFeeService.getQuarterlyFilteredFees("Sep", fees)).isEmpty();
        assertThat(studentFeeService.getQuarterlyFilteredFees("Oct", fees)).isEmpty();
        assertThat(studentFeeService.getQuarterlyFilteredFees("Nov", fees)).isEmpty();
    }

    @Test
    void quarterlyReminderForThirdQuarterWindowIsEmptyWhenAnyRecordIsThirdOrLater() {
        StudentFee enrollment = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");
        enrollment.setPaymentOrder(PaymentOrder.FIRST);
        StudentFee thirdJun = quarterlyFee("26001", LocalDate.of(2026, 6, 8), "INV-002");
        thirdJun.setPaymentOrder(PaymentOrder.THIRD);
        StudentFee firstOct = quarterlyFee("26001", LocalDate.of(2026, 10, 5), "INV-003");
        firstOct.setPaymentOrder(PaymentOrder.FIRST);

        List<StudentFee> fees = List.of(enrollment, thirdJun, firstOct);

        assertThat(studentFeeService.getQuarterlyFilteredFees("Dec", fees)).isEmpty();
        assertThat(studentFeeService.getQuarterlyFilteredFees("Jan", fees)).isEmpty();
    }

    @Test
    void quarterlyReminderForFourthQuarterWindowIsEmptyWhenAnyRecordIsFourth() {
        StudentFee enrollment = quarterlyFee("26001", LocalDate.of(2026, 8, 15), "INV-001");
        enrollment.setPaymentOrder(PaymentOrder.FIRST);
        StudentFee fourthJun = quarterlyFee("26001", LocalDate.of(2026, 6, 8), "INV-002");
        fourthJun.setPaymentOrder(PaymentOrder.FOURTH);

        List<StudentFee> fees = List.of(enrollment, fourthJun);

        assertThat(studentFeeService.getQuarterlyFilteredFees("Feb", fees)).isEmpty();
        assertThat(studentFeeService.getQuarterlyFilteredFees("Mar", fees)).isEmpty();
    }

    private StudentFee semiAnnualFee(String studentNumber, LocalDate date, String invoiceNumber) {
        StudentFee fee = monthlyFee(studentNumber, null, date, invoiceNumber);
        fee.setFrequency("Semi-Annually");
        fee.setInstallmentAmount(5000.0);
        return fee;
    }

    @Test
    void semiAnnualReminderIsNotExtractedWhenPaymentOrderIsSecond() {
        StudentFee first = semiAnnualFee("26001", LocalDate.of(2026, 8, 1), "INV-001");
        first.setPaymentOrder(PaymentOrder.FIRST);
        StudentFee second = semiAnnualFee("26001", LocalDate.of(2026, 8, 10), "INV-002");
        second.setPaymentOrder(PaymentOrder.SECOND);

        assertThat(studentFeeService.getSemiAnnualFilteredFees("Dec", List.of(first, second))).isEmpty();
    }

    @Test
    void semiAnnualReminderIsNotExtractedWhenPaymentOrderIsThirdOrLater() {
        StudentFee first = semiAnnualFee("26001", LocalDate.of(2026, 8, 1), "INV-001");
        first.setPaymentOrder(PaymentOrder.FIRST);
        StudentFee third = semiAnnualFee("26001", LocalDate.of(2026, 8, 10), "INV-002");
        third.setPaymentOrder(PaymentOrder.THIRD);

        assertThat(studentFeeService.getSemiAnnualFilteredFees("Dec", List.of(first, third))).isEmpty();
    }

    @Test
    void semiAnnualReminderIsNotExtractedWhenAnOlderSecondOrderFollowsANewerFirst() {
        // "latest payment order" alone would see FIRST on the newest record and
        // wrongly extract, so the SECOND record settles it regardless of order.
        StudentFee secondAug = semiAnnualFee("26001", LocalDate.of(2026, 6, 8), "INV-001");
        secondAug.setPaymentOrder(PaymentOrder.SECOND);
        StudentFee firstNov = semiAnnualFee("26001", LocalDate.of(2026, 11, 16), "INV-002");
        firstNov.setPaymentOrder(PaymentOrder.FIRST);

        assertThat(studentFeeService.getSemiAnnualFilteredFees("Dec", List.of(secondAug, firstNov))).isEmpty();
    }

    @Test
    void semiAnnualReminderIsStillExtractedWhenOnlyFirstOrderWasPaid() {
        StudentFee fee = semiAnnualFee("26001", LocalDate.of(2026, 8, 15), "INV-001");
        fee.setPaymentOrder(PaymentOrder.FIRST);

        List<StudentFee> reminders = studentFeeService.getSemiAnnualFilteredFees("Dec", List.of(fee));

        assertThat(reminders).hasSize(1);
        assertThat(reminders.get(0).getPenaltyAmount()).isEqualTo(60.0);
    }

    @Test
    void semiAnnualReminderIsStillExtractedWhenNoPaymentOrderIsRecorded() {
        StudentFee fee = semiAnnualFee("26001", LocalDate.of(2026, 8, 15), "INV-001");

        assertThat(studentFeeService.getSemiAnnualFilteredFees("Dec", List.of(fee))).hasSize(1);
    }

    /**
     * When an edit does not supply particulars, the value is still rebuilt from
     * the fee type and payable amount rather than left stale.
     */
    @Test
    void updateRebuildsTuitionParticularsFromThePayableAmount() {
        StudentFee existing = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 3), "INV-1");
        existing.setSoaNumber("SOA-1");
        existing.setFeeType("Tuition Fee");
        existing.setParticulars("Payment for Tuition Fee|1|500.0");

        when(feeRepository.findBySoaNumber("SOA-1")).thenReturn(Optional.of(existing));
        when(feeRepository.save(any(StudentFee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentFee updates = new StudentFee();
        updates.setFeeType("Tuition Fee");
        updates.setPayableAmount(1500.0);
        // No particulars sent, so the stale amount is refreshed from the new total.
        updates.setParticulars(null);

        studentFeeService.updateFeeBySoaNumber("SOA-1", updates);

        ArgumentCaptor<StudentFee> captor = ArgumentCaptor.forClass(StudentFee.class);
        verify(feeRepository).save(captor.capture());
        assertThat(captor.getValue().getParticulars()).isEqualTo("Payment for Tuition Fee|1|1500.0");
    }

    @Test
    void updateRefreshesThePriceOfASingleItemParticulars() {
        StudentFee existing = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 3), "INV-1");
        existing.setSoaNumber("SOA-1");
        existing.setFeeType("Point of Sale");
        existing.setParticulars("Field Trip|1|1000.00");

        when(feeRepository.findBySoaNumber("SOA-1")).thenReturn(Optional.of(existing));
        when(feeRepository.save(any(StudentFee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentFee updates = new StudentFee();
        updates.setFeeType("Point of Sale");
        updates.setPayableAmount(1200.0);

        studentFeeService.updateFeeBySoaNumber("SOA-1", updates);

        ArgumentCaptor<StudentFee> captor = ArgumentCaptor.forClass(StudentFee.class);
        verify(feeRepository).save(captor.capture());
        assertThat(captor.getValue().getParticulars()).isEqualTo("Field Trip|1|1200.0");
    }

    @Test
    void updateLeavesAMultiItemBreakdownAlone() {
        StudentFee existing = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 3), "INV-1");
        existing.setSoaNumber("SOA-1");
        existing.setFeeType("Book Purchase");
        String breakdown = "Reading Essentials|1|820.00~Beacon for Values|1|560.00";
        existing.setParticulars(breakdown);

        when(feeRepository.findBySoaNumber("SOA-1")).thenReturn(Optional.of(existing));
        when(feeRepository.save(any(StudentFee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentFee updates = new StudentFee();
        updates.setFeeType("Book Purchase");
        updates.setPayableAmount(5000.0);

        studentFeeService.updateFeeBySoaNumber("SOA-1", updates);

        ArgumentCaptor<StudentFee> captor = ArgumentCaptor.forClass(StudentFee.class);
        verify(feeRepository).save(captor.capture());
        // One aggregate payable amount must not overwrite per-book prices.
        assertThat(captor.getValue().getParticulars()).isEqualTo(breakdown);
    }

    /**
     * Particulars is editable by quantity and price, but only in the encoded
     * form the ledger parses, so a well-formed value from the caller is stored.
     */
    @Test
    void updateAcceptsCallerEditedParticulars() {
        StudentFee existing = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 3), "INV-1");
        existing.setSoaNumber("SOA-1");
        existing.setFeeType("Point of Sale");
        existing.setParticulars("Field Trip|1|1000.00~Penalty|1|500.00");

        when(feeRepository.findBySoaNumber("SOA-1")).thenReturn(Optional.of(existing));
        when(feeRepository.save(any(StudentFee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentFee updates = new StudentFee();
        updates.setFeeType("Point of Sale");
        updates.setPayableAmount(2000.0);
        updates.setParticulars("Field Trip|3|1500.00~Penalty|2|500.00");

        studentFeeService.updateFeeBySoaNumber("SOA-1", updates);

        ArgumentCaptor<StudentFee> captor = ArgumentCaptor.forClass(StudentFee.class);
        verify(feeRepository).save(captor.capture());
        // Quantities and prices are the caller's to correct.
        assertThat(captor.getValue().getParticulars()).isEqualTo("Field Trip|3|1500.00~Penalty|2|500.00");
    }

    @Test
    void updateFallsBackToDerivedParticularsWhenCallerSendsGarbage() {
        StudentFee existing = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 3), "INV-1");
        existing.setSoaNumber("SOA-1");
        existing.setFeeType("Tuition Fee");
        existing.setParticulars("Payment for Tuition Fee|1|500.0");

        when(feeRepository.findBySoaNumber("SOA-1")).thenReturn(Optional.of(existing));
        when(feeRepository.save(any(StudentFee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentFee updates = new StudentFee();
        updates.setFeeType("Tuition Fee");
        updates.setPayableAmount(1500.0);
        // Missing the qty/price separators, so the ledger could not parse it.
        updates.setParticulars("total nonsense");

        studentFeeService.updateFeeBySoaNumber("SOA-1", updates);

        ArgumentCaptor<StudentFee> captor = ArgumentCaptor.forClass(StudentFee.class);
        verify(feeRepository).save(captor.capture());
        assertThat(captor.getValue().getParticulars()).isEqualTo("Payment for Tuition Fee|1|1500.0");
    }

    @Test
    void updateRejectsParticularsWithNonNumericAmounts() {
        StudentFee existing = monthlyFee("26001", PaymentMonth.Aug, LocalDate.of(2026, 8, 3), "INV-1");
        existing.setSoaNumber("SOA-1");
        existing.setFeeType("Point of Sale");
        existing.setParticulars("Field Trip|1|1000.00");

        when(feeRepository.findBySoaNumber("SOA-1")).thenReturn(Optional.of(existing));
        when(feeRepository.save(any(StudentFee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentFee updates = new StudentFee();
        updates.setFeeType("Point of Sale");
        updates.setPayableAmount(1000.0);
        updates.setParticulars("Field Trip|one thousand|1000.00");

        studentFeeService.updateFeeBySoaNumber("SOA-1", updates);

        ArgumentCaptor<StudentFee> captor = ArgumentCaptor.forClass(StudentFee.class);
        verify(feeRepository).save(captor.capture());
        // Falls back rather than storing a value the ledger cannot parse.
        assertThat(captor.getValue().getParticulars()).isEqualTo("Field Trip|1|1000.0");
    }

    private StudentFee monthlyFee(String studentNumber, PaymentMonth paymentMonth, LocalDate date, String invoiceNumber) {
        StudentFee fee = new StudentFee();
        fee.setStudentNumber(studentNumber);
        fee.setStudentName("Student " + studentNumber);
        fee.setFrequency("Monthly");
        fee.setLevel("Grade 1");
        // null means "no payment month recorded", which the quarterly and
        // semi-annual helpers rely on.
        fee.setPaymentMonth(paymentMonth == null ? null : paymentMonth.name());
        fee.setDate(date);
        fee.setInvoiceNumber(invoiceNumber);
        fee.setInstallmentAmount(500.0);
        return fee;
    }

    private StudentFee quarterlyFee(String studentNumber, LocalDate date, String invoiceNumber) {
        StudentFee fee = monthlyFee(studentNumber, null, date, invoiceNumber);
        fee.setFrequency("Quarterly");
        fee.setInstallmentAmount(1500.0);
        return fee;
    }
    
}