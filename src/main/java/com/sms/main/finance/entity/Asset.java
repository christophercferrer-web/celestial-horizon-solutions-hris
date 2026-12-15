package com.sms.main.finance.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// One row per school asset. Covers every category of asset the school tracks:
// physical (equipment, furniture, vehicles, computers, tools), digital
// (software licences, cloud subscriptions, digital files), financial
// (investments, prepaid expenses, receivables) and human (skills,
// certifications, responsibilities). The category only changes what the
// type/description mean, so a single table keeps filtering and valuation
// uniform. Status flows NEW -> IN_USE -> UNDER_REPAIR -> RETIRED; disposalDate
// marks the end of the lifecycle. Vendor fields keep the supplier trail next
// to the record instead of a separate table.
@Getter
@Setter
@Entity
@Table(name = "asset")
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "asset_name")
    private String assetName;

    @Column(name = "asset_type")
    private String assetType; // e.g. Equipment, Furniture, Vehicle, Computer, Software License, Subscription, Investment

    private String category; // PHYSICAL, DIGITAL, FINANCIAL, HUMAN

    @Column(name = "asset_tag", unique = true, length = 50)
    private String assetTag; // unique ID/tag physically or logically attached to the asset

    @Column(name = "responsible_person")
    private String responsiblePerson; // who owns or is responsible for it

    private String location; // where the asset is stored or used

    private String status; // NEW, IN_USE, UNDER_REPAIR, RETIRED

    @Column(name = "purchase_cost", precision = 19, scale = 2)
    private BigDecimal purchaseCost;

    @Column(name = "current_value", precision = 19, scale = 2)
    private BigDecimal currentValue;

    @Column(precision = 19, scale = 2)
    private BigDecimal depreciation; // recorded value drop, entered manually

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;

    @Column(name = "warranty_expiry")
    private LocalDate warrantyExpiry;

    @Column(name = "expected_lifespan")
    private String expectedLifespan; // free text, e.g. "5 years"

    @Column(name = "disposal_date")
    private LocalDate disposalDate;

    @Column(name = "vendor_name")
    private String vendorName;

    @Column(name = "vendor_contact")
    private String vendorContact;

    @Column(name = "service_agreement")
    private String serviceAgreement; // service agreement notes
}
