package com.sms.main.finance.entity;

import com.sms.main.finance.service.StudentFeeService;
import com.sms.main.governance.entity.User;
import com.sms.main.students.entity.EnrollmentStatus;
import com.sms.main.students.entity.Student;
import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "student_fees")
public class StudentFee {

    // 🔑 Primary Key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 📄 Identifiers
    @Column(unique = true, nullable = false)
    private String soaNumber;       // Statement of Account Number
    private String invoiceNumber;   // Invoice Number

    // 👤 Student Info (copied, no link)
    private String lrn;             // Learner Reference Number
    private String studentNumber;   // Internal student number
    private String studentName;     // Optional snapshot of name

    // 🏫 Academic Details
    private String level;
    private String section;
    private String frequency;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_order", length = 20)
    private PaymentOrder paymentOrder;

    // Months this payment settles, comma-delimited in school-year order,
    // e.g. "Jun", "Oct,Nov". A String rather than the PaymentMonth enum so a
    // single statement can cover several months at once. Readers that need one
    // month take the latest in the August-July cycle, which is how a value
    // settled later implies the earlier months in the same list are settled too.
    private String paymentMonth;

    // School year the payment is for, e.g. "2026" or "2027". Kept as a string
    // because the school year is identified by its starting year, not a full date.
    private String paymentYear;

    // Full academic year this statement belongs to, e.g. "2026-2027". Unlike
    // paymentYear, which is only recorded for monthly tuition, this is stamped on
    // every row, so it is what the statement list filters on. It is derived
    // server-side in StudentFeeService rather than trusted from the client.
    private String schoolYear = "2026-2027";

    private String feeType;         

    // 💰 Payment Information
    private String paymentMethod; 
    private String bankIssuer;  
    private String checkNumber;     
    private String checkDate;       
    private Double payableAmount;
    private Double installmentAmount;
    private Double totalAmount;
    private Double discountAmount;
    private Double penaltyAmount;

    // 📅 Dates
    private LocalDate date;      
    private LocalDate transDate = LocalDate.now();

    // 📋 Status
    @Enumerated(EnumType.STRING)
    @Column(name = "enrollment_status")
    private EnrollmentStatus status = EnrollmentStatus.PENDING;

    // 📝 Particulars
    @Column(length = 1000)
    private String particulars;     

    // 👥 Customer Details
    private String customerName;
    private String address;
    private String customerContact;
    private String customerGender;

    // 👨‍💼 System/User Info
    private String userKey;       
    private String cashierName;
         
}