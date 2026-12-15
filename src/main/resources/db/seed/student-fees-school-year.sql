-- Add the school year to student statements.
--
-- student_fees already carried payment_year, but that is only recorded for monthly
-- tuition: pay-tuition.html sends it solely when the frequency is Monthly, so
-- quarterly, POS and book rows left it NULL. Filtering a list by that column alone
-- would hide every non-monthly fee.
--
-- school_year holds the full academic year, e.g. "2026-2027", matching grades,
-- attendance, traits, remarks, customer statements and teacher schedules. It is
-- stamped on every row, so the statement list can filter on an exact match.
--
-- The backfill prefers payment_year, because it is the authoritative statement of
-- which school year a monthly payment settles, and only falls back to the
-- transaction date when payment_year is absent. That ordering matters: a payment
-- collected during enrollment in late July is recorded against the coming year,
-- and deriving from its transaction date would file it under the year that is
-- ending.
--
-- The August-July cycle is why the date fallback shifts: January through July
-- belong to the school year that began the previous August.
--
-- The column is added as NOT NULL DEFAULT '2026-2027', and existing rows are
-- backfilled unconditionally further down. The backfill matters because this
-- project runs with spring.jpa.hibernate.ddl-auto=update, so the column may
-- already exist as a plain nullable column by the time this script runs; in that
-- case the ALTER is skipped and the backfill is the only thing that tags the
-- existing rows.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

-- MySQL does not support ADD COLUMN IF NOT EXISTS, so the column is added only
-- when it is genuinely absent. This keeps the script safely rerunnable.
SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'student_fees' AND COLUMN_NAME = 'school_year'
);
SET @add_col_sql = IF(
    @col_exists = 0,
    'ALTER TABLE student_fees ADD COLUMN school_year VARCHAR(20) NOT NULL DEFAULT ''2026-2027'' AFTER payment_year',
    'DO 0'
);
PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

-- ===== Backfill =====
--
-- 1. Rows with a usable payment_year are labelled from it. payment_year stores the
--    starting year, so "2026" means the 2026-2027 school year.
UPDATE student_fees
SET school_year = CONCAT(TRIM(payment_year), '-', CAST(CAST(TRIM(payment_year) AS UNSIGNED) + 1 AS CHAR))
WHERE payment_year IS NOT NULL
  AND TRIM(payment_year) <> ''
  AND TRIM(payment_year) REGEXP '^[0-9]{4}$';

-- 2. Everything else falls back to the transaction date, shifted into the
--    August-July cycle. Rows predating the column also land here when their
--    transaction date is missing.
UPDATE student_fees
SET school_year = CONCAT(
        IF(MONTH(COALESCE(trans_date, date)) >= 8, YEAR(COALESCE(trans_date, date)), YEAR(COALESCE(trans_date, date)) - 1),
        '-',
        IF(MONTH(COALESCE(trans_date, date)) >= 8, YEAR(COALESCE(trans_date, date)) + 1, YEAR(COALESCE(trans_date, date)))
    )
WHERE (school_year IS NULL OR school_year = '')
  AND COALESCE(trans_date, date) IS NOT NULL;

-- 3. Last resort: no usable date either, so they are all filed under the current
--    school year, which is what they predate.
UPDATE student_fees SET school_year = '2026-2027' WHERE school_year IS NULL OR school_year = '';

-- ===== Apply the default and NOT NULL to a pre-existing column =====
--
-- Only needed when the column was created by Hibernate rather than by the ALTER
-- above. Skipped when the default is already in place, so this stays rerunnable.
-- Safe to run after the backfill because no NULL values remain.

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'student_fees'
      AND COLUMN_NAME = 'school_year' AND COLUMN_DEFAULT IS NULL
);
SET @add_col_sql = IF(
    @col_exists > 0,
    'ALTER TABLE student_fees MODIFY COLUMN school_year VARCHAR(20) NOT NULL DEFAULT ''2026-2027''',
    'DO 0'
);
PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

-- ===== Confirm the result =====
SELECT school_year, COUNT(*) AS rows_total
FROM student_fees
GROUP BY school_year
ORDER BY school_year;