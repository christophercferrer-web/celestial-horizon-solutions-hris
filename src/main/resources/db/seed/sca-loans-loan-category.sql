-- Add a dedicated category for SSS loan programs.
--
-- Existing SSS rows are left uncategorized because their free-text reason
-- cannot reliably identify Salary, Calamity, or Emergency loans.
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

SET @col_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'sca_loans'
      AND COLUMN_NAME = 'loan_category'
);

SET @add_col_sql = IF(
    @col_exists = 0,
    'ALTER TABLE sca_loans ADD COLUMN loan_category VARCHAR(50) NULL AFTER loan_type',
    'DO 0'
);

PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

SELECT loan_type, loan_category, COUNT(*) AS rows_total
FROM sca_loans
WHERE UPPER(loan_type) = 'SSS'
GROUP BY loan_type, loan_category
ORDER BY loan_category;
