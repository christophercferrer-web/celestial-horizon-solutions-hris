-- Employee Details (HR records) table.
--
-- employees-list.html records government IDs (SSS, TIN, PhilHealth, Pag-IBIG,
-- GSIS), employment details, personal extras, HR records and the biometric ID
-- per staff account. Core identity/login/compensation columns stay on users,
-- so this table is 1:1 with users via a unique user_id.
--
-- Development gets the table from spring.jpa.hibernate.ddl-auto=update; this
-- script covers environments where DDL is controlled by hand.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

CREATE TABLE IF NOT EXISTS employee_details (
    id                       BIGINT       NOT NULL AUTO_INCREMENT,
    user_id                  BIGINT       NOT NULL,
    sss_number               VARCHAR(50)  NULL,
    tin_number               VARCHAR(50)  NULL,
    philhealth_number        VARCHAR(50)  NULL,
    pagibig_mid_number       VARCHAR(50)  NULL,
    gsis_number              VARCHAR(50)  NULL,
    employment_status        VARCHAR(30)  NULL,
    date_hired               VARCHAR(10)  NULL,
    job_title                VARCHAR(100) NULL,
    department               VARCHAR(100) NULL,
    employment_type          VARCHAR(30)  NULL,
    work_schedule            VARCHAR(100) NULL,
    salary_grade             VARCHAR(30)  NULL,
    payroll_frequency        VARCHAR(30)  NULL,
    allowance_details        TEXT         NULL,
    date_of_birth            VARCHAR(10)  NULL,
    civil_status             VARCHAR(30)  NULL,
    nationality              VARCHAR(50)  NULL,
    emergency_contact_name   VARCHAR(100) NULL,
    emergency_contact_number VARCHAR(50)  NULL,
    dependents               TEXT         NULL,
    educational_background   TEXT         NULL,
    licenses_certifications  TEXT         NULL,
    performance_evaluations  TEXT         NULL,
    leave_credits            TEXT         NULL,
    training_records         TEXT         NULL,
    disciplinary_records     TEXT         NULL,
    separation_date          VARCHAR(10)  NULL,
    biometric_id             VARCHAR(50)  NULL,
    created_date             DATETIME     NULL,
    updated_date             DATETIME     NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_employee_details_user_id (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Confirm the result.
SELECT COUNT(*) AS employee_detail_rows FROM employee_details;
