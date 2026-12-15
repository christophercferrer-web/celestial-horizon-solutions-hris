package com.sms.main.shared.entity;

import com.sms.main.academics.dto.TeacherWithUserDTO;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.academics.entity.Teacher;
import com.sms.main.finance.dto.StudentFeeDTO;
import com.sms.main.finance.entity.PaymentOrder;
import com.sms.main.finance.entity.StudentFee;
import com.sms.main.governance.dto.CurrentUserDTO;
import com.sms.main.governance.dto.LoginRequest;
import com.sms.main.governance.dto.RegisterRequest;
import com.sms.main.governance.entity.User;
import com.sms.main.people.entity.PersonnelStatus;
import com.sms.main.shared.dto.PageResponse;
import com.sms.main.students.dto.StudentAverageDTO;
import com.sms.main.students.dto.StudentQuarterDTO;
import com.sms.main.students.dto.StudentSubjectGradeDTO;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DtoPojoTest {

    @Test
    void currentUserDtoShouldExposeConstructorValues() {
        CurrentUserDTO dto = new CurrentUserDTO(
            1L,
            "Jane",
            "A.",
            "Doe",
            "123 Main St",
            "jane.doe@example.com",
             "user-key",
            "STUDENT",
            "09171234567",
            "Female",
            true,
            "ACC-123456"
        );

        assertEquals(1L, dto.getId());
        assertEquals("Jane", dto.getFirstName());
        assertEquals("A.", dto.getMiddleName());
        assertEquals("Doe", dto.getLastName());
        assertEquals("123 Main St", dto.getAddress());
        assertEquals("jane.doe@example.com", dto.getEmail());
        assertEquals("user-key", dto.getUserKey());
        assertEquals("STUDENT", dto.getRole());
        assertEquals("09171234567", dto.getContact());
        assertEquals("Female", dto.getGender());
        assertEquals(true, dto.getIsEmployee());
        assertEquals("ACC-123456", dto.getAccountNumber());
    }

    @Test
    void loginRequestShouldAllowPropertyAccess() {
        LoginRequest dto = new LoginRequest();
        dto.setEmail("login@example.com");
        dto.setPassword("secret");

        assertEquals("login@example.com", dto.getEmail());
        assertEquals("secret", dto.getPassword());
    }

    @Test
    void registerRequestShouldAllowPropertyAccess() {
        RegisterRequest dto = new RegisterRequest();
        dto.setEmail("register@example.com");
        dto.setPassword("secret123");
        dto.setPhone("09170000000");
        dto.setFirstName("John");
        dto.setMiddleName("Q.");
        dto.setLastName("Public");
        dto.setAddress("456 Elm St");
        dto.setGender("Male");

        assertEquals("register@example.com", dto.getEmail());
        assertEquals("secret123", dto.getPassword());
        assertEquals("09170000000", dto.getPhone());
        assertEquals("John", dto.getFirstName());
        assertEquals("Q.", dto.getMiddleName());
        assertEquals("Public", dto.getLastName());
        assertEquals("456 Elm St", dto.getAddress());
        assertEquals("Male", dto.getGender());
    }

    @Test
    void pageResponseShouldStorePagingValues() {
        PageResponse<String> dto = new PageResponse<>();
        dto.setContent(List.of("item-1", "item-2"));
        dto.setPageNumber(2);
        dto.setPageSize(10);
        dto.setTotalElements(25);
        dto.setTotalPages(3);

        assertEquals(List.of("item-1", "item-2"), dto.getContent());
        assertEquals(2, dto.getPageNumber());
        assertEquals(10, dto.getPageSize());
        assertEquals(25L, dto.getTotalElements());
        assertEquals(3, dto.getTotalPages());
    }

    @Test
    void studentQuarterDtoShouldExposeBooleanProperties() {
        StudentQuarterDTO dto = new StudentQuarterDTO();
        dto.setEnableQ1(true);
        dto.setEnableQ2(false);
        dto.setEnableQ3(true);
        dto.setEnableQ4(false);

        assertTrue(dto.getEnableQ1());
        assertFalse(dto.getEnableQ2());
        assertTrue(dto.getEnableQ3());
        assertFalse(dto.getEnableQ4());
    }

    @Test
    void studentAverageDtoShouldExposeConstructorFields() {
        StudentAverageDTO dto = new StudentAverageDTO(
            "S001",
            "Alice",
            "Female",
            Level.GRADE_1,
            Section.RAINBOW,
            88.5
        );

        assertEquals("S001", dto.getStudentNumber());
        assertEquals("Alice", dto.getStudentName());
        assertEquals("Female", dto.getGender());
        assertEquals(Level.GRADE_1, dto.getLevel());
        assertEquals(Section.RAINBOW, dto.getSection());
        assertEquals(88.5, dto.getAverageGrade());
    }

    @Test
    void studentSubjectGradeDtoShouldExposeConstructorFields() {
        StudentSubjectGradeDTO dto = new StudentSubjectGradeDTO(
            "S002",
            "Bob",
            "Male",
            Level.GRADE_2,
            Section.SUN,
            Quarter.Q3,
            11L,
            "Mathematics",
            91.0
        );

        assertEquals("S002", dto.getStudentNumber());
        assertEquals("Bob", dto.getStudentName());
        assertEquals("Male", dto.getGender());
        assertEquals(Level.GRADE_2, dto.getLevel());
        assertEquals(Section.SUN, dto.getSection());
        assertEquals(Quarter.Q3, dto.getQuarter());
        assertEquals(11L, dto.getSubjectId());
        assertEquals("Mathematics", dto.getSubject());
        assertEquals(91.0, dto.getAverageGrade());
    }

    @Test
    void teacherWithUserDtoShouldMapFromTeacherAndUser() {
        Teacher teacher = new Teacher();
        teacher.setId(5L);
        teacher.setEmployeeNumber("T-001");
        teacher.setStatus(PersonnelStatus.ACTIVE);
        teacher.setAdvisoryLevel("GRADE_5");
        teacher.setAdvisorySection("MOON");

        User user = new User();
        user.setEmail("teacher@example.com");
        user.setFirstName("Mary");
        user.setLastName("Smith");
        user.setGender("Female");

        TeacherWithUserDTO dto = new TeacherWithUserDTO(teacher, user);

        assertEquals(5L, dto.getId());
        assertEquals("T-001", dto.getEmployeeNumber());
        assertEquals("teacher@example.com", dto.getEmail());
        assertEquals("ACTIVE", dto.getStatus());
        assertEquals("GRADE_5", dto.getAdvisoryLevel());
        assertEquals("MOON", dto.getAdvisorySection());
        assertEquals("Mary", dto.getFirstName());
        assertEquals("Smith", dto.getLastName());
        assertEquals("Female", dto.getGender());
    }

    @Test
    void studentFeeDtoShouldMapFromEntityFields() {
        StudentFee fee = new StudentFee();
        fee.setSoaNumber("SOA-123");
        fee.setInvoiceNumber("INV-456");
        fee.setCustomerName("Luke Skywalker");
        fee.setStudentNumber("STU-789");
        fee.setCustomerContact("09181234567");
        fee.setCustomerGender("Male");
        fee.setAddress("Galaxy Far Far Away");
        fee.setLevel("GRADE_6");
        fee.setSection("COLLINS");
        fee.setFeeType("Tuition");
        fee.setFrequency("Monthly");
        fee.setParticulars("Tuition fee payment");
        fee.setPaymentOrder(PaymentOrder.SECOND);
        fee.setPaymentYear("2026");
        fee.setPaymentMethod("Cash");
        fee.setPaymentMonth("Mar");
        fee.setBankIssuer("Bank of the Galaxy");
        fee.setCheckNumber("CHK-001");
        fee.setCheckDate("2026-08-03");
        fee.setPayableAmount(1234.56);
        fee.setDiscountAmount(10.0);
        fee.setPenaltyAmount(5.0);
        fee.setTotalAmount(1229.56);
        fee.setCashierName("Leia Organa");
        fee.setDate(LocalDate.of(2026, 8, 3));

        StudentFeeDTO dto = new StudentFeeDTO(fee);

        assertEquals("SOA-123", dto.soaNumber);
        assertEquals("INV-456", dto.invoiceNumber);
        assertEquals("Luke Skywalker", dto.customerName);
        assertEquals("STU-789", dto.studentNumber);
        assertEquals("09181234567", dto.customerContact);
        assertEquals("Male", dto.customerGender);
        assertEquals("Galaxy Far Far Away", dto.address);
        assertEquals("GRADE_6", dto.level);
        assertEquals("COLLINS", dto.section);
        assertEquals("Tuition", dto.feeType);
        assertEquals("Monthly", dto.frequency);
        assertEquals("Tuition fee payment", dto.particulars);
        assertEquals(PaymentOrder.SECOND, dto.paymentOrder);
        assertEquals("2026", dto.paymentYear);
        assertEquals("Cash", dto.paymentMethod);
        assertEquals("Mar", dto.paymentMonth);
        assertEquals("Bank of the Galaxy", dto.bankIssuer);
        assertEquals("CHK-001", dto.checkNumber);
        assertEquals("2026-08-03", dto.checkDate);
        assertEquals(1234.56, dto.payableAmount);
        assertEquals(10.0, dto.discountAmount);
        assertEquals(5.0, dto.penaltyAmount);
        assertEquals(1229.56, dto.totalAmount);
        assertEquals("Leia Organa", dto.cashierName);
        assertEquals("2026-08-03", dto.date);
    }
}