package com.sms.main.finance.dto;

import com.sms.main.finance.entity.Customer;
import com.sms.main.finance.entity.CustomerFee;
import com.sms.main.finance.entity.Payment;
import com.sms.main.finance.entity.PaymentMonth;
import com.sms.main.finance.entity.PaymentOrder;
import com.sms.main.governance.entity.User;
public class CustomerFeeDTO {

    // 🔑 Identifiers
    public Long id;
    public String soaNumber;
    public String invoiceNumber;

    // 📄 Fee Details
    public String frequency;
    public PaymentOrder paymentOrder;
    public PaymentMonth paymentMonth;
    public String feeType;
    // School year this statement belongs to, e.g. "2026-2027". Exposed so the
    // list can confirm which year a row was filed under.
    public String schoolYear;

    // 💰 Payment Information
    public String paymentMethod;
    public String bankIssuer;
    public String checkNumber;
    public String checkDate;
    public Double payableAmount;
    public Double installmentAmount;
    public Double totalAmount;
    public Double discountAmount;
    public Double penaltyAmount;

    // 📅 Dates
    public String date;
    public String transDate;

    // 📝 Particulars
    public String particulars;

    // 👥 Customer Details
    public String customerName;
    public String address;
    public String customerContact;
    public String customerGender;

    // 👨‍💼 System / User Info
    public String userKey;
    public String cashierName;

    public CustomerFeeDTO() {}

    public CustomerFeeDTO(CustomerFee fee) {
        this.id = fee.getId();
        this.soaNumber = fee.getSoaNumber();
        this.invoiceNumber = fee.getInvoiceNumber();
        this.frequency = fee.getFrequency();
        this.feeType = fee.getFeeType();
        this.schoolYear = fee.getSchoolYear();
        this.paymentMethod = fee.getPaymentMethod();
        this.bankIssuer = fee.getBankIssuer();
        this.checkNumber = fee.getCheckNumber();
        this.checkDate = fee.getCheckDate();
        this.payableAmount = fee.getPayableAmount();
        this.installmentAmount = fee.getInstallmentAmount();
        this.totalAmount = fee.getTotalAmount();
        this.discountAmount = fee.getDiscountAmount();
        this.penaltyAmount = fee.getPenaltyAmount();
        this.date = fee.getDate() != null ? fee.getDate().toString() : null;
        this.transDate = fee.getTransDate() != null ? fee.getTransDate().toString() : null;
        this.particulars = fee.getParticulars();
        this.customerName = fee.getCustomerName();
        this.address = fee.getAddress();
        this.customerContact = fee.getCustomerContact();
        this.customerGender = fee.getCustomerGender();
        this.userKey = fee.getUserKey();
        this.cashierName = fee.getCashierName();
    }

}