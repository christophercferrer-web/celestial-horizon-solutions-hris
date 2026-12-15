-- Asset register table.
--
-- asset-list.html / add-asset.html / edit-asset.html track every category of
-- school asset: physical (equipment, furniture, vehicles, computers, tools),
-- digital (software licences, cloud subscriptions, digital files), financial
-- (investments, prepaid expenses, receivables) and human (skills,
-- certifications, responsibilities). The category only changes what the
-- type/description mean, so one table keeps filtering and valuation uniform.
--
-- Development gets the table from spring.jpa.hibernate.ddl-auto=update; this
-- script covers environments where DDL is controlled by hand.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

CREATE TABLE IF NOT EXISTS asset (
    id                  BIGINT        NOT NULL AUTO_INCREMENT,
    asset_name          VARCHAR(150)  NULL,
    asset_type          VARCHAR(100)  NULL,
    category            VARCHAR(30)   NULL,
    asset_tag           VARCHAR(50)   NULL,
    responsible_person  VARCHAR(100)  NULL,
    location            VARCHAR(150)  NULL,
    status              VARCHAR(30)   NULL,
    purchase_cost       DECIMAL(19,2) NULL,
    current_value       DECIMAL(19,2) NULL,
    depreciation        DECIMAL(19,2) NULL,
    purchase_date       DATE          NULL,
    warranty_expiry     DATE          NULL,
    expected_lifespan   VARCHAR(50)   NULL,
    disposal_date       DATE          NULL,
    vendor_name         VARCHAR(150)  NULL,
    vendor_contact      VARCHAR(150)  NULL,
    service_agreement   TEXT          NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_asset_asset_tag (asset_tag)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Confirm the result.
SELECT COUNT(*) AS asset_rows FROM asset;
