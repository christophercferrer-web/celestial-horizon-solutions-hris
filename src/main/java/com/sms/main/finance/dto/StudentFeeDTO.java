package com.sms.main.finance.dto;

import com.sms.main.finance.entity.Customer;
import com.sms.main.finance.entity.Payment;
import com.sms.main.finance.entity.PaymentOrder;
import com.sms.main.finance.entity.StudentFee;
import com.sms.main.students.entity.Student;
public class StudentFeeDTO {

    // 🔑 Identifiers
    public String soaNumber;
    public String invoiceNumber;

    // 👤 Student / Customer Info
    public String customerName;
    public String lrn;
    public String studentName;
    public String studentNumber;
    public String customerContact;
    public String customerGender;
    public String address;

    // 🏫 Academic / Fee Details
    public String level;
    public String section;
    public String feeType;
    public String frequency;
    public PaymentOrder paymentOrder;
    public String paymentYear;
    // Full academic year the statement is filed under, e.g. "2026-2027". Stamped on
    // every row by the service, so the list can filter on an exact match.
    public String schoolYear;
    public String particulars;

    // 💰 Payment Information
    public String paymentMethod;
    public String paymentMonth;
    public String bankIssuer;
    public String checkNumber;
    public String checkDate;
    public Double payableAmount;
    public Double installmentAmount;
    public Double totalAmount;
    public Double discountAmount;
    public Double penaltyAmount;
    public String cashierName;

    // 📅 Dates
    // transDate is the server-stamped transaction date and is what the statement
    // list orders by. It has to be exposed here: without it the client-side sort
    // on transDate sees undefined for every row, every comparator returns NaN,
    // and the sort silently does nothing.
    public String date;
    public String transDate;

    // ✅ Constructors
    public StudentFeeDTO() {}

    // Map from entity
    public StudentFeeDTO(StudentFee fee) {
        this.soaNumber = fee.getSoaNumber();
        this.invoiceNumber = fee.getInvoiceNumber();
        this.customerName = fee.getCustomerName();
        this.lrn = fee.getLrn();
        this.studentName = fee.getStudentName();
        this.studentNumber = fee.getStudentNumber();
        this.customerContact = fee.getCustomerContact();
        this.customerGender = fee.getCustomerGender();
        this.address = fee.getAddress();

        this.level = fee.getLevel();
        this.section = fee.getSection();
        this.feeType = fee.getFeeType();
        this.frequency = fee.getFrequency();
        this.particulars = fee.getParticulars();
        this.paymentOrder = fee.getPaymentOrder();
        this.paymentYear = fee.getPaymentYear();
        this.schoolYear = fee.getSchoolYear();
        this.paymentMethod = fee.getPaymentMethod();
        this.paymentMonth = fee.getPaymentMonth();
        this.bankIssuer = fee.getBankIssuer();
        this.checkNumber = fee.getCheckNumber();
        this.checkDate = fee.getCheckDate();
        this.payableAmount = fee.getPayableAmount();
        this.installmentAmount = fee.getInstallmentAmount();
        this.discountAmount = fee.getDiscountAmount();
        this.penaltyAmount = fee.getPenaltyAmount();
        this.totalAmount = fee.getTotalAmount();
        this.cashierName = fee.getCashierName();

        this.date = fee.getDate() != null ? fee.getDate().toString() : null;
        this.transDate = fee.getTransDate() != null ? fee.getTransDate().toString() : null;
    }

}