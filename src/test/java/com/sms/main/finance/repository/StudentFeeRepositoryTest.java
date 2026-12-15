package com.sms.main.finance.repository;

import com.sms.main.academics.entity.Grade;
import com.sms.main.finance.entity.Payment;
import com.sms.main.finance.entity.StudentFee;
import com.sms.main.students.entity.EnrollmentStatus;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class StudentFeeRepositoryTest {

    @Autowired
    private StudentFeeRepository studentFeeRepository;

    @Autowired
    private StudentRepository studentRepository;

    private Student createStudent(String name) {
        Student s = new Student();
        s.setFirstName(name);
        s.setLrn("123456789012");           // learner reference number
        s.setStudentNumber("123456789012"); // internal student number
        return studentRepository.save(s);
    }

    private StudentFee createFee(Student student, String soaNumber, String userKey, String level) {
        StudentFee fee = new StudentFee();
        fee.setSoaNumber(soaNumber);
        fee.setFeeType("Tuition Fee");
        fee.setLevel(level);
        fee.setFrequency("Monthly");
        fee.setPaymentMethod("Cash");
        fee.setStatus(EnrollmentStatus.PENDING);
        fee.setParticulars("Test fee");
        fee.setPayableAmount(1000.0);
        fee.setInstallmentAmount(500.0);
        fee.setTotalAmount(1000.0);
        fee.setDate(LocalDate.now());
        fee.setUserKey(userKey);
        fee.setCustomerName(student.getFirstName());
        fee.setAddress("123 Street");
        fee.setCustomerContact("1234567890");
        fee.setCustomerGender("Male");

        // ✅ Copy student number from Student
        fee.setStudentNumber(student.getStudentNumber());

        return studentFeeRepository.save(fee);
    }

    @Test
    void testExistsBySoaNumber() {
        Student student = createStudent("Alice");
        createFee(student, "SOA-001", "user123", "Beginner");

        boolean exists = studentFeeRepository.existsBySoaNumber("SOA-001");
        assertThat(exists).isTrue();

        boolean notExists = studentFeeRepository.existsBySoaNumber("SOA-999");
        assertThat(notExists).isFalse();
    }

    @Test
    void testFindBySoaNumber() {
        Student student = createStudent("Bob");
        createFee(student, "SOA-002", "user456", "Intermediate");

        var feeOpt = studentFeeRepository.findBySoaNumber("SOA-002");
        assertThat(feeOpt).isPresent();
        assertThat(feeOpt.get().getStudentNumber()).isEqualTo("123456789012");
    }

    @SuppressWarnings("null")
    @Test
    void testFindByUserKeyPage() {
        Student student = createStudent("David");
        createFee(student, "SOA-004", "user999", "Beginner");
        createFee(student, "SOA-005", "user999", "Intermediate");

        Page<StudentFee> page = studentFeeRepository.findByUserKey("user999", PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent())
                .extracting(StudentFee::getSoaNumber)
                .containsExactlyInAnyOrder("SOA-004", "SOA-005");
    }

    private StudentFee createBackDatedFee(Student student, String soaNumber,
                                         LocalDate paymentDate, LocalDate transDate) {
        StudentFee fee = createFee(student, soaNumber, "user777", "Grade 4");
        fee.setDate(paymentDate);
        fee.setTransDate(transDate);
        return studentFeeRepository.save(fee);
    }

    /**
     * The statement list scopes rows by school year. A payment whose cashier-typed
     * "Date of Payment" falls in the previous cycle is still part of the current one
     * when the transaction itself landed inside the window, so the filter has to be
     * matched against transDate. Filtering on "date" hid these rows entirely.
     */
    @Test
    void testFindByFiltersMatchesSchoolYearOnTransactionDate() {
        Student student = createStudent("Eve");
        createBackDatedFee(student, "SOA-006", LocalDate.of(2026, 6, 3), LocalDate.of(2026, 10, 1));

        Page<StudentFee> page = studentFeeRepository.findByFilters(
                null, null, null, null,
                LocalDate.of(2026, 8, 1), LocalDate.of(2027, 7, 31),
                null, null,
                PageRequest.of(0, 10));

        assertThat(page.getContent())
                .extracting(StudentFee::getSoaNumber)
                .contains("SOA-006");
    }

    @Test
    void testFindByFiltersExcludesTransactionsOutsideSchoolYear() {
        Student student = createStudent("Frank");
        createBackDatedFee(student, "SOA-007", LocalDate.of(2025, 10, 1), LocalDate.of(2025, 10, 1));

        Page<StudentFee> page = studentFeeRepository.findByFilters(
                null, null, null, null,
                LocalDate.of(2026, 8, 1), LocalDate.of(2027, 7, 31),
                null, null,
                PageRequest.of(0, 10));

        assertThat(page.getContent()).isEmpty();
    }

    /**
     * Legacy rows saved before trans_date was captured must still be reachable, so
     * the filter falls back to "date" rather than letting them vanish.
     */
    @Test
    void testFindByFiltersFallsBackToDateWhenTransDateMissing() {
        Student student = createStudent("Grace");
        createBackDatedFee(student, "SOA-008", LocalDate.of(2026, 9, 15), null);

        Page<StudentFee> page = studentFeeRepository.findByFilters(
                null, null, null, null,
                LocalDate.of(2026, 8, 1), LocalDate.of(2027, 7, 31),
                null, null,
                PageRequest.of(0, 10));

        assertThat(page.getContent())
                .extracting(StudentFee::getSoaNumber)
                .contains("SOA-008");
    }

    /**
     * An enrollment-season payment: monthly tuition tagged for the coming year but
     * collected a few days before the cycle opens. Both dates sit before the
     * 2026-2027 window, so only the payment_year tag can keep it in scope.
     */
    @Test
    void testFindByFiltersIncludesRowTaggedForYearDespitePreCycleDate() {
        Student student = createStudent("Ivy");
        StudentFee fee = createBackDatedFee(student, "SOA-009",
                LocalDate.of(2026, 2, 4), LocalDate.of(2026, 7, 27));
        fee.setPaymentYear("2026");
        fee.setSchoolYear("2026-2027");
        fee.setFrequency("Monthly");
        fee.setPaymentMonth("Feb");
        studentFeeRepository.save(fee);

        Page<StudentFee> page = studentFeeRepository.findByFilters(
                null, null, null, null,
                LocalDate.of(2026, 8, 1), LocalDate.of(2027, 7, 31),
                "2026", "2026-2027",
                PageRequest.of(0, 10));

        assertThat(page.getContent())
                .extracting(StudentFee::getSoaNumber)
                .contains("SOA-009");
    }

    /**
     * The same row must not leak into a different year. Tagging is per-year, so a row
     * tagged 2026 is out of scope when 2027-2028 is selected.
     */
    @Test
    void testFindByFiltersExcludesRowTaggedForDifferentYear() {
        Student student = createStudent("Jack");
        StudentFee fee = createBackDatedFee(student, "SOA-010",
                LocalDate.of(2026, 2, 4), LocalDate.of(2026, 7, 27));
        fee.setPaymentYear("2026");
        fee.setSchoolYear("2026-2027");
        fee.setFrequency("Monthly");
        studentFeeRepository.save(fee);

        Page<StudentFee> page = studentFeeRepository.findByFilters(
                null, null, null, null,
                LocalDate.of(2027, 8, 1), LocalDate.of(2028, 7, 31),
                "2027", "2027-2028",
                PageRequest.of(0, 10));

        assertThat(page.getContent())
                .extracting(StudentFee::getSoaNumber)
                .doesNotContain("SOA-010");
    }

    /**
     * payment_year is only populated for monthly tuition, so quarterly/POS/book rows
     * stay NULL there. They must still be reachable through the date bounds rather
     * than disappearing from every school year.
     */
    @Test
    void testFindByFiltersKeepsUntaggedNonMonthlyRowsViaDates() {
        Student student = createStudent("Kara");
        StudentFee fee = createBackDatedFee(student, "SOA-011",
                LocalDate.of(2026, 10, 2), LocalDate.of(2026, 10, 2));
        fee.setFrequency("Quarterly");
        fee.setPaymentYear(null);
        fee.setSchoolYear("2026-2027");
        studentFeeRepository.save(fee);

        Page<StudentFee> page = studentFeeRepository.findByFilters(
                null, null, null, null,
                LocalDate.of(2026, 8, 1), LocalDate.of(2027, 7, 31),
                "2026", "2026-2027",
                PageRequest.of(0, 10));

        assertThat(page.getContent())
                .extracting(StudentFee::getSoaNumber)
                .contains("SOA-011");
    }

}