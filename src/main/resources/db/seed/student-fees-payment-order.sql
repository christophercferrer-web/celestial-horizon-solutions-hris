-- Widen student_fees.payment_order to hold the PaymentOrder enum names.
--
-- PaymentOrder is persisted as text, including "RESERVATION". Existing
-- databases may still have a narrower VARCHAR or a MySQL ENUM column, and
-- Hibernate's ddl-auto=update does not widen existing columns.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

-- Show the current column definition.
SELECT COLUMN_NAME, COLUMN_TYPE, CHARACTER_MAXIMUM_LENGTH
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'student_fees'
  AND COLUMN_NAME = 'payment_order';

SET @needs_widen = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'student_fees'
      AND COLUMN_NAME = 'payment_order'
      AND NOT (DATA_TYPE = 'varchar' AND CHARACTER_MAXIMUM_LENGTH >= 20)
);

SET @widen_sql = IF(
    @needs_widen > 0,
    'ALTER TABLE student_fees MODIFY COLUMN payment_order VARCHAR(20) NULL',
    'DO 0'
);

PREPARE widen_stmt FROM @widen_sql;
EXECUTE widen_stmt;
DEALLOCATE PREPARE widen_stmt;

-- Confirm the result.
SELECT COLUMN_TYPE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'student_fees'
  AND COLUMN_NAME = 'payment_order';
