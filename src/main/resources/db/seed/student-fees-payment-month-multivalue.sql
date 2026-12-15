-- Widen student_fees.payment_month so one statement can list several months.
--
-- The column used to be a MySQL ENUM of the PaymentMonth constants, which
-- allowed only a single month per statement. It is now a String holding one or
-- more months in school-year order, e.g. "Oct" or "Oct,Nov", so a single
-- billing statement can settle several months at once.
--
-- This matters more than it looks: an ENUM column silently rejects "Oct,Nov"
-- with "Data truncated for column 'payment_month'", and Hibernate's
-- ddl-auto=update never changes column types, so the migration has to run by
-- hand.
--
-- Existing values ("Aug", "Sep", ...) are valid single months and are left
-- untouched. Safe to rerun against MySQL 8 after selecting the sms_db database.

-- Show the current column definition.
SELECT COLUMN_NAME, COLUMN_TYPE, CHARACTER_MAXIMUM_LENGTH
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'student_fees'
  AND COLUMN_NAME = 'payment_month';

-- Widen anything that is not already a VARCHAR(50). That covers the ENUM this
-- script was written for, a short VARCHAR left over from @Enumerated, and any
-- other narrow type, while leaving an already-widened column alone.
SET @needs_widen = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'student_fees'
      AND COLUMN_NAME = 'payment_month'
      AND NOT (DATA_TYPE = 'varchar' AND CHARACTER_MAXIMUM_LENGTH >= 50)
);

SET @widen_sql = IF(
    @needs_widen > 0,
    'ALTER TABLE student_fees MODIFY COLUMN payment_month VARCHAR(50) NULL',
    'DO 0'
);

PREPARE widen_stmt FROM @widen_sql;
EXECUTE widen_stmt;
DEALLOCATE PREPARE widen_stmt;

-- ===== Confirm the result =====
-- payment_month must now be varchar(50). The longest list is all twelve
-- months, e.g. "Aug,Sep,Oct,Nov,Dec,Jan,Feb,Mar,Apr,May,Jun,Jul" (47 chars).
SELECT COLUMN_TYPE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'student_fees'
  AND COLUMN_NAME = 'payment_month';

SELECT payment_month, COUNT(*) AS rows_total
FROM student_fees
WHERE payment_month IS NOT NULL
GROUP BY payment_month
ORDER BY payment_month;

