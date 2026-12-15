package com.sms.main.governance.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;

@Getter
@Setter
@Entity
public class SystemConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String schoolYear;

    @Column(columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean gradingQ1;

    @Column(columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean gradingQ2;

    @Column(columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean gradingQ3;

    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean gradingQ4;

    private boolean enrollmentOpen;
    private boolean parentPortalEnabled;
    private boolean maintenanceMode;

    @Column(columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean autoPayrollDeduction = true;

}