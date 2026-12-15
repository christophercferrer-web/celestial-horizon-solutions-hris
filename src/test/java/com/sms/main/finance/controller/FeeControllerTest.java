package com.sms.main.finance.controller;

import com.sms.main.academics.entity.Grade;
import com.sms.main.finance.dto.StudentFeeDTO;
import com.sms.main.finance.entity.StudentFee;
import com.sms.main.finance.service.StudentFeeService;
import com.sms.main.students.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FeeController.class)
@AutoConfigureMockMvc(addFilters = false)
class FeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentFeeService feeService;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
    }

    @Test
    void testCreateFeeSuccess() throws Exception {
        session.setAttribute("userKey", "user123");
        session.setAttribute("firstName", "Alice");
        session.setAttribute("lastName", "Smith");
        session.setAttribute("contact", "1234567890");
        session.setAttribute("email", "alice@example.com");
        session.setAttribute("gender", "Female");

        StudentFee fee = new StudentFee();
        fee.setInvoiceNumber("SOA-20260515-123456");

        when(feeService.saveFee(any(StudentFee.class), Mockito.eq("user123"),
                Mockito.eq("Alice Smith"), Mockito.eq("1234567890"),
                Mockito.eq("alice@example.com"), Mockito.eq("Female")))
                .thenReturn(fee);

        mockMvc.perform(post("/api/fees")
                        .session(session)
                        .contentType("application/json")
                        .content("{\"feeType\":\"Tuition Fee\",\"level\":\"Grade 1\","
                                + "\"frequency\":\"Monthly\",\"paymentMonth\":\"Jun\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invoiceNumber").value("SOA-20260515-123456"));
    }

    /**
     * One payment covering several months is a single statement, not one row
     * per month.
     */
    @Test
    void createFeeStoresCommaDelimitedMonthsOnASingleStatement() throws Exception {
        session.setAttribute("userKey", "user123");

        when(feeService.saveFee(any(StudentFee.class), Mockito.eq("user123"),
                Mockito.anyString(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/fees")
                        .session(session)
                        .contentType("application/json")
                        .content("{\"feeType\":\"Tuition Fee\",\"level\":\"Grade 1\",\"frequency\":\"Monthly\","
                                + "\"paymentMonth\":\"Oct,Nov\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentMonth").value("Oct,Nov"));

        // One statement covers every selected month, so the service is called once.
        ArgumentCaptor<StudentFee> captor = ArgumentCaptor.forClass(StudentFee.class);
        verify(feeService, times(1)).saveFee(captor.capture(), Mockito.eq("user123"),
                Mockito.anyString(), Mockito.any(), Mockito.any(), Mockito.any());
        assertThat(captor.getValue().getPaymentMonth()).isEqualTo("Oct,Nov");
    }

    /**
     * Months are stored in the August-July billing cycle, not calendar order, so
     * a June/July/August payment sorts as Aug,Jun,Jul.
     */
    @Test
    void createFeeNormalisesMonthsIntoSchoolYearOrder() throws Exception {
        session.setAttribute("userKey", "user123");

        when(feeService.saveFee(any(StudentFee.class), Mockito.eq("user123"),
                Mockito.anyString(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Out of cycle order, with whitespace, a duplicate and lower case, so the
        // stored value is always canonical.
        mockMvc.perform(post("/api/fees")
                        .session(session)
                        .contentType("application/json")
                        .content("{\"feeType\":\"Tuition Fee\",\"frequency\":\"Monthly\","
                                + "\"paymentMonth\":\" jul , Jun ,Aug,jun\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentMonth").value("Aug,Jun,Jul"));
    }

    @Test
    void updateFeeNormalisesMonthsAndKeepsIdentity() throws Exception {
        session.setAttribute("userKey", "user123");

        when(feeService.updateFeeBySoaNumber(Mockito.eq("SOA-1"), any(StudentFee.class)))
                .thenAnswer(invocation -> Optional.of(new StudentFeeDTO()));

        mockMvc.perform(put("/api/fees/SOA-1")
                        .session(session)
                        .contentType("application/json")
                        .content("{\"frequency\":\"Monthly\",\"paymentMonth\":\" nov , Oct ,Nov\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<StudentFee> captor = ArgumentCaptor.forClass(StudentFee.class);
        verify(feeService).updateFeeBySoaNumber(Mockito.eq("SOA-1"), captor.capture());
        // Stored in billing order with the canonical casing, duplicates removed.
        assertThat(captor.getValue().getPaymentMonth()).isEqualTo("Oct,Nov");
        // The path decides which statement is written; the body cannot rename it.
        assertThat(captor.getValue().getSoaNumber()).isNull();
    }

    @Test
    void updateFeeRejectsMonthlyPaymentWithNoMonth() throws Exception {
        session.setAttribute("userKey", "user123");

        mockMvc.perform(put("/api/fees/SOA-1")
                        .session(session)
                        .contentType("application/json")
                        .content("{\"frequency\":\"Monthly\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("A payment month is required for monthly billing."));

        verify(feeService, never()).updateFeeBySoaNumber(Mockito.anyString(), any(StudentFee.class));
    }

    @Test
    void updateFeeRejectsUnknownPaymentMonth() throws Exception {
        session.setAttribute("userKey", "user123");

        mockMvc.perform(put("/api/fees/SOA-1")
                        .session(session)
                        .contentType("application/json")
                        .content("{\"frequency\":\"Monthly\",\"paymentMonth\":\"Oct,Bogus\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Unknown payment month: Oct,Bogus"));

        verify(feeService, never()).updateFeeBySoaNumber(Mockito.anyString(), any(StudentFee.class));
    }

    @Test
    void updateFeeClearsMonthsWhenNotMonthly() throws Exception {
        session.setAttribute("userKey", "user123");

        when(feeService.updateFeeBySoaNumber(Mockito.eq("SOA-1"), any(StudentFee.class)))
                .thenAnswer(invocation -> Optional.of(new StudentFeeDTO()));

        mockMvc.perform(put("/api/fees/SOA-1")
                        .session(session)
                        .contentType("application/json")
                        .content("{\"frequency\":\"Quarterly\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<StudentFee> captor = ArgumentCaptor.forClass(StudentFee.class);
        verify(feeService).updateFeeBySoaNumber(Mockito.eq("SOA-1"), captor.capture());
        assertThat(captor.getValue().getPaymentMonth()).isNull();
    }

    @Test
    void updateFeeRequiresASession() throws Exception {
        mockMvc.perform(put("/api/fees/SOA-1")
                        .contentType("application/json")
                        .content("{\"frequency\":\"Quarterly\"}"))
                .andExpect(status().isUnauthorized());

        verify(feeService, never()).updateFeeBySoaNumber(Mockito.anyString(), any(StudentFee.class));
    }

    @Test
    void updateFeeReturnsNotFoundForUnknownSoa() throws Exception {
        session.setAttribute("userKey", "user123");

        when(feeService.updateFeeBySoaNumber(Mockito.eq("SOA-NOPE"), any(StudentFee.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/fees/SOA-NOPE")
                        .session(session)
                        .contentType("application/json")
                        .content("{\"frequency\":\"Quarterly\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createFeeRejectsUnknownPaymentMonth() throws Exception {
        session.setAttribute("userKey", "user123");

        mockMvc.perform(post("/api/fees")
                        .session(session)
                        .contentType("application/json")
                        .content("{\"feeType\":\"Tuition Fee\",\"frequency\":\"Monthly\","
                                + "\"paymentMonth\":\"Jun,Notamonth\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Unknown payment month: Jun,Notamonth"));

        // Nothing is saved when a month cannot be read.
        verify(feeService, never()).saveFee(any(StudentFee.class), Mockito.anyString(),
                Mockito.anyString(), Mockito.any(), Mockito.any(), Mockito.any());
    }

    @Test
    void createFeeRejectsMonthlyBillingWithNoPaymentMonth() throws Exception {
        session.setAttribute("userKey", "user123");

        mockMvc.perform(post("/api/fees")
                        .session(session)
                        .contentType("application/json")
                        .content("{\"feeType\":\"Tuition Fee\",\"level\":\"Grade 1\",\"frequency\":\"Monthly\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("A payment month is required for monthly billing."));

        // A Monthly statement with no month would show a blank month in the ledger.
        verify(feeService, never()).saveFee(any(StudentFee.class), Mockito.anyString(),
                Mockito.anyString(), Mockito.any(), Mockito.any(), Mockito.any());
    }

    @Test
    void testCreateFeeUnauthorized() throws Exception {
        mockMvc.perform(post("/api/fees")
                        .contentType("application/json")
                        .content("{\"feeType\":\"Tuition Fee\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Unauthorized"));
    }

    @Test
    void testGetStudentFeesAdmin() throws Exception {
        session.setAttribute("userKey", "user123");
        session.setAttribute("role", "ADMIN");

        StudentFeeDTO dto = new StudentFeeDTO();
        dto.invoiceNumber = "SOA-20260515-123456";
        Page<StudentFeeDTO> page = new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1);

        when(feeService.getAllStudentFees(PageRequest.of(0, 10))).thenReturn(page);

        mockMvc.perform(get("/api/fees/student-fees").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].invoiceNumber").value("SOA-20260515-123456"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void testGetStudentFeesFiltersByFeeTypeAndStudentName() throws Exception {
        session.setAttribute("userKey", "user123");
        session.setAttribute("role", "ADMIN");
        Page<StudentFeeDTO> result = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        LocalDate startDate = LocalDate.of(2026, 9, 1);
        LocalDate endDate = LocalDate.of(2026, 9, 30);
        // No schoolYear param, so the controller forwards null for both the starting
        // year and the label, and the service falls back to date-only filtering.
        when(feeService.getFeesByFilters(isNull(), Mockito.eq(""), Mockito.eq("Chris"),
                Mockito.eq("Point of Sale"), Mockito.eq(startDate), Mockito.eq(endDate), isNull(),
                isNull(), Mockito.eq(PageRequest.of(0, 10))))
                .thenReturn(result);

        mockMvc.perform(get("/api/fees/student-fees")
                        .session(session)
                        .param("studentNumber", "")
                        .param("studentName", "Chris")
                        .param("feeType", "Point of Sale")
                        .param("startDate", "2026-09-01")
                        .param("endDate", "2026-09-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        verify(feeService).getFeesByFilters(
                null, "", "Chris", "Point of Sale", startDate, endDate, null, null,
                PageRequest.of(0, 10));
    }

    @Test
    void testGetStudentFeesMapsSchoolYearLabelToStartingYear() throws Exception {
        session.setAttribute("userKey", "user123");
        session.setAttribute("role", "ADMIN");
        Page<StudentFeeDTO> result = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        // The UI sends the label "2026-2027" but payment_year stores the starting
        // year "2026", so the controller has to split it and pass both along.
        when(feeService.getFeesByFilters(isNull(), isNull(), isNull(), isNull(),
                isNull(), isNull(), Mockito.eq("2026"), Mockito.eq("2026-2027"),
                Mockito.eq(PageRequest.of(0, 10))))
                .thenReturn(result);

        mockMvc.perform(get("/api/fees/student-fees")
                        .session(session)
                        .param("schoolYear", "2026-2027"))
                .andExpect(status().isOk());

        verify(feeService).getFeesByFilters(
                null, null, null, null, null, null, "2026", "2026-2027",
                PageRequest.of(0, 10));
    }

    @Test
    void testGetStudentFeesUnauthorized() throws Exception {
        mockMvc.perform(get("/api/fees/student-fees"))
                .andExpect(status().isUnauthorized());
    }

        @Test
        void cashBasisFeesAreExcludedFromPaymentReminders() throws Exception {
                mockMvc.perform(get("/api/fees/reminders")
                                                .param("frequency", "Cash-Basis")
                                                .param("level", "Grade 1")
                                                .param("paymentMonth", "Sep"))
                                .andExpect(status().isOk())
                                .andExpect(content().json("[]"));
        }

        @Test
        void cashBasisFeesAreExcludedWhenReminderFrequencyIsNotSpecified() throws Exception {
                StudentFee cashBasis = new StudentFee();
                cashBasis.setFrequency("Cash-Basis");
                cashBasis.setStudentName("Cash Student");

                StudentFee monthly = new StudentFee();
                monthly.setFrequency("Monthly");
                monthly.setStudentName("Monthly Student");

                when(feeService.getAllTuitionFees()).thenReturn(List.of(cashBasis, monthly));

                mockMvc.perform(get("/api/fees/reminders"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(1)))
                                .andExpect(jsonPath("$[0].frequency").value("Monthly"));
        }

    @Test
    void testGetFeeBySOAFound() throws Exception {
        StudentFeeDTO dto = new StudentFeeDTO();
        dto.invoiceNumber = "SOA-20260515-123456";

        when(feeService.getFeeBySOA("SOA-20260515-123456")).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/fees/soa/SOA-20260515-123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invoiceNumber").value("SOA-20260515-123456"));
    }

    @Test
    void testGetFeeBySOANotFound() throws Exception {
        when(feeService.getFeeBySOA("SOA-999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/fees/soa/SOA-999"))
                .andExpect(status().isNotFound());
    }

    @Test
        void testUpdateInvoiceNumberSuccess() throws Exception {
        StudentFeeDTO dto = new StudentFeeDTO();
        dto.soaNumber = "SOA-20260515-123456";
        dto.invoiceNumber = "INV-NEW";

        LocalDate today = LocalDate.now();

        when(feeService.updateInvoiceNumberBySoaNumber(
                "SOA-20260515-123456", "INV-NEW", today, "Grade 3", "COLLINS"))
                .thenReturn(Optional.of(dto));

        mockMvc.perform(put("/api/fees/SOA-20260515-123456/invoice")
                        .contentType("application/json")
                        .content("{\"invoiceNumber\":\"INV-NEW\",\"invoiceDate\":\"" + today
                                + "\",\"level\":\"Grade 3\",\"section\":\"COLLINS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soaNumber").value("SOA-20260515-123456"))
                .andExpect(jsonPath("$.invoiceNumber").value("INV-NEW"));
        }

        @Test
        void testUpdateInvoiceNumberNotFound() throws Exception {
        LocalDate today = LocalDate.now();

        when(feeService.updateInvoiceNumberBySoaNumber(
                "SOA-999", "INV-NEW", today, "Grade 3", "COLLINS"))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/fees/SOA-999/invoice")
                        .contentType("application/json")
                        .content("{\"invoiceNumber\":\"INV-NEW\",\"invoiceDate\":\"" + today
                                + "\",\"level\":\"Grade 3\",\"section\":\"COLLINS\"}"))
                .andExpect(status().isNotFound());
        }

}