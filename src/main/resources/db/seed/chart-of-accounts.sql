-- Chart of Accounts seed data.
-- Default accounts for a school ERP. Development gets the table from
-- spring.jpa.hibernate.ddl-auto=update; this script covers environments
-- where DDL is controlled by hand.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

CREATE TABLE IF NOT EXISTS chart_of_accounts (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    account_code  VARCHAR(20)  NOT NULL,
    name          VARCHAR(150) NOT NULL,
    account_type  VARCHAR(30)  NOT NULL,
    parent_code   VARCHAR(20)  NULL,
    is_active     BIT          NULL,
    description   VARCHAR(500) NULL,
    created_date  DATETIME     NULL,
    updated_date  DATETIME     NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_chart_accounts_code (account_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS journal_entries (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    entry_number    VARCHAR(30)   NOT NULL,
    entry_date      DATE          NOT NULL,
    reference_type  VARCHAR(30)   NULL,
    reference_id    BIGINT        NULL,
    reference_code  VARCHAR(100)  NULL,
    memo            VARCHAR(500)  NULL,
    total_debit     DECIMAL(19,2) NULL,
    total_credit    DECIMAL(19,2) NULL,
    status          VARCHAR(20)   NOT NULL,
    created_by      VARCHAR(100)  NULL,
    created_date    DATETIME      NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_journal_entries_number (entry_number)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS journal_lines (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    journal_entry_id  BIGINT        NOT NULL,
    account_code      VARCHAR(20)   NOT NULL,
    debit             DECIMAL(19,2) NULL,
    credit            DECIMAL(19,2) NULL,
    description       VARCHAR(500)  NULL,
    PRIMARY KEY (id),
    KEY idx_journal_lines_entry (journal_entry_id),
    KEY idx_journal_lines_account (account_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Seed the default chart of accounts (idempotent).
INSERT IGNORE INTO chart_of_accounts (account_code, name, account_type, parent_code, is_active, description, created_date) VALUES
('1000', 'Cash on Hand',            'ASSET',    NULL, 1, 'Petty cash and drawer cash',           NOW()),
('1010', 'Cash in Bank',            'ASSET',    NULL, 1, 'Deposits and bank transfers',          NOW()),
('1200', 'Accounts Receivable',     'ASSET',    NULL, 1, 'Amounts owed by students/customers',   NOW()),
('1500', 'Equipment & Furniture',   'ASSET',    NULL, 1, 'Physical assets: computers, furniture',NOW()),
('2000', 'Accounts Payable',        'LIABILITY',NULL, 1, 'Amounts owed to suppliers',            NOW()),
('2100', 'Loans Payable',           'LIABILITY',NULL, 1, 'Outstanding loan balances',            NOW()),
('3000', "Owner's Equity",          'EQUITY',   NULL, 1, 'Capital contributed by owner',         NOW()),
('3100', 'Retained Earnings',       'EQUITY',   NULL, 1, 'Accumulated net income',               NOW()),
('4100', 'Tuition Revenue',         'REVENUE',  NULL, 1, 'Student tuition payments',             NOW()),
('4200', 'Service Revenue',         'REVENUE',  NULL, 1, 'Service and miscellaneous income',      NOW()),
('4300', 'Sales Revenue',           'REVENUE',  NULL, 1, 'POS and book sales',                   NOW()),
('5100', 'Salary Expense',          'EXPENSE',  NULL, 1, 'Employee salaries and wages',          NOW()),
('5200', 'Utilities Expense',       'EXPENSE',  NULL, 1, 'Electricity, water, internet',         NOW()),
('5300', 'Office Supplies Expense', 'EXPENSE',  NULL, 1, 'Consumable office supplies',           NOW());

-- Confirm the result.
SELECT COUNT(*) AS chart_account_rows FROM chart_of_accounts;
SELECT COUNT(*) AS journal_entry_rows FROM journal_entries;
SELECT COUNT(*) AS journal_line_rows FROM journal_lines;
