package com.sms.main.finance.entity;

import com.sms.main.governance.entity.User;
import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "customer_fees")
public class CustomerFee {

    // 🔑 Primary Key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 📄 Identifiers
    @Column(unique = true, nullable = false)
    private String soaNumber;       // Statement of Account Number
    private String invoiceNumber;   // Invoice Number
        
    private String frequency;

    private String feeType;         

    // School year this fee belongs to, e.g. "2026-2027". Defaults to the current
    // school year so newly created rows are always tagged. Customer statements were
    // previously only identifiable by their dates, which made a POS sale collected
    // during enrollment for the coming year indistinguishable from one that really
    // belonged to the year still in progress.
    private String schoolYear = "2026-2027";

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