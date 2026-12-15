-- Drop the orphan student_id column from student_fees.
--
-- The StudentFee entity stores the student as a denormalised snapshot
-- (lrn, student_number, student_name, user_key) and deliberately keeps no
-- foreign key. The student_fees table however carried a student_id column
-- declared NOT NULL with no default and mapped by no entity field, so every
-- insert failed with:
--
--   Field 'student_id' doesn't have a default value
--
-- Dropping the column restores the table to the shape the entity expects. No
-- code reads or writes student_id, so nothing else is affected.
--
-- Run once. Safe to rerun against MySQL 8 after selecting the sms_db database:
-- the column is dropped only when it is actually present.
--
-- Note: MySQL has no DROP COLUMN IF EXISTS, so the presence check goes through
-- information_schema and a prepared statement.

-- Show what will be removed, and how much data it holds.
SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'student_fees'
  AND COLUMN_NAME = 'student_id';

-- Capture the current values before dropping them, in case they are needed later.
-- SELECT student_id, COUNT(*) AS rows_total
-- FROM student_fees
-- GROUP BY student_id
-- ORDER BY rows_total DESC;

SET @col_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'student_fees'
      AND COLUMN_NAME = 'student_id'
);

SET @drop_col_sql = IF(
    @col_exists > 0,
    'ALTER TABLE student_fees DROP COLUMN student_id',
    'DO 0'
);

PREPARE drop_col_stmt FROM @drop_col_sql;
EXECUTE drop_col_stmt;
DEALLOCATE PREPARE drop_col_stmt;

-- ===== Confirm the result =====
-- Returns zero rows once the column is gone.
SELECT COLUMN_NAME
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'student_fees'
  AND COLUMN_NAME = 'student_id';
