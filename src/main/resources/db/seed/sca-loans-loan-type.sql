-- Add the loan type to SCA loan records.
--
-- The Loans list now shows a Loan Type column, and every loan booked so far is
-- an SCA loan, so the column defaults to 'SCA'. Existing rows are backfilled to
-- the same value so historic records never show an empty type.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

-- MySQL does not support ADD COLUMN IF NOT EXISTS, so the column is added only when
-- it is genuinely absent. This keeps the script safely rerunnable.
SET @col_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'sca_loans'
      AND COLUMN_NAME = 'loan_type'
);

SET @add_col_sql = IF(
    @col_exists = 0,
    'ALTER TABLE sca_loans ADD COLUMN loan_type VARCHAR(50) DEFAULT ''SCA'' AFTER reason',
    'DO 0'
);

PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

-- Backfill rows written before the column existed.
UPDATE sca_loans
SET loan_type = 'SCA'
WHERE loan_type IS NULL OR loan_type = '';

-- Confirm the result.
SELECT loan_type, COUNT(*) AS rows_total
FROM sca_loans
GROUP BY loan_type
ORDER BY loan_type;