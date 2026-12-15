-- Add the payment year to tuition fee records.
--
-- The Pay Tuition form now records which school year a payment is for, so
-- statements from different years can be told apart even when the payment month
-- and date are similar.
--
-- payment_year holds the school year by its starting year, e.g. "2026" or "2027".
-- Existing rows are backfilled from their payment date's year so historic
-- statements keep a sensible value instead of a blank one.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

-- MySQL does not support ADD COLUMN IF NOT EXISTS, so the column is added only when
-- it is genuinely absent. This keeps the script safely rerunnable.
SET @col_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'student_fees'
      AND COLUMN_NAME = 'payment_year'
);

SET @add_col_sql = IF(
    @col_exists = 0,
    'ALTER TABLE student_fees ADD COLUMN payment_year VARCHAR(4) NULL AFTER payment_month',
    'DO 0'
);

PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

-- Backfill from the existing payment date's year.
UPDATE student_fees
SET payment_year = CAST(YEAR(date) AS CHAR)
WHERE payment_year IS NULL
  AND date IS NOT NULL;

-- Confirm the result.
SELECT payment_year, COUNT(*) AS rows_total
FROM student_fees
GROUP BY payment_year
ORDER BY payment_year;
