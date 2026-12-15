-- Remove the legacy required year/month columns from substitution_late.
--
-- Hibernate's ddl-auto=update added calendar_year/calendar_month when the
-- entity mappings were made explicit, but it does not remove the old columns.
-- Those legacy NOT NULL columns then reject inserts from the current entity.
--
-- Run against the application database after the current entity has created
-- calendar_year and calendar_month. Existing period values are copied before
-- the obsolete columns are removed. Safe to rerun against MySQL 8.

SELECT COLUMN_NAME, IS_NULLABLE, COLUMN_DEFAULT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'substitution_late'
  AND COLUMN_NAME IN ('year', 'month', 'calendar_year', 'calendar_month')
ORDER BY COLUMN_NAME;

SET @legacy_columns = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'substitution_late'
      AND COLUMN_NAME IN ('year', 'month')
);

SET @calendar_columns = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'substitution_late'
      AND COLUMN_NAME IN ('calendar_year', 'calendar_month')
);

SET @needs_migration = IF(@legacy_columns = 2 AND @calendar_columns = 2, 1, 0);

SET @copy_period_sql = IF(
    @needs_migration = 1,
    'UPDATE substitution_late SET calendar_year = `year`, calendar_month = `month`',
    'DO 0'
);
PREPARE copy_period_stmt FROM @copy_period_sql;
EXECUTE copy_period_stmt;
DEALLOCATE PREPARE copy_period_stmt;

SET @legacy_index_exists = (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'substitution_late'
      AND INDEX_NAME = 'uk_substitution_late_employee_month'
);

SET @drop_legacy_index_sql = IF(
    @needs_migration = 1 AND @legacy_index_exists > 0,
    'ALTER TABLE substitution_late DROP INDEX uk_substitution_late_employee_month',
    'DO 0'
);
PREPARE drop_legacy_index_stmt FROM @drop_legacy_index_sql;
EXECUTE drop_legacy_index_stmt;
DEALLOCATE PREPARE drop_legacy_index_stmt;

SET @drop_year_sql = IF(
    @needs_migration = 1,
    'ALTER TABLE substitution_late DROP COLUMN `year`',
    'DO 0'
);
PREPARE drop_year_stmt FROM @drop_year_sql;
EXECUTE drop_year_stmt;
DEALLOCATE PREPARE drop_year_stmt;

SET @drop_month_sql = IF(
    @needs_migration = 1,
    'ALTER TABLE substitution_late DROP COLUMN `month`',
    'DO 0'
);
PREPARE drop_month_stmt FROM @drop_month_sql;
EXECUTE drop_month_stmt;
DEALLOCATE PREPARE drop_month_stmt;

SET @calendar_index_exists = (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'substitution_late'
      AND INDEX_NAME = 'uk_substitution_late_employee_month'
);

SET @add_calendar_index_sql = IF(
    @calendar_columns = 2 AND @calendar_index_exists = 0,
    'ALTER TABLE substitution_late ADD UNIQUE KEY uk_substitution_late_employee_month (user_id, calendar_year, calendar_month)',
    'DO 0'
);
PREPARE add_calendar_index_stmt FROM @add_calendar_index_sql;
EXECUTE add_calendar_index_stmt;
DEALLOCATE PREPARE add_calendar_index_stmt;

-- Confirm only the mapped period columns and matching unique key remain.
SELECT COLUMN_NAME
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'substitution_late'
  AND COLUMN_NAME IN ('year', 'month', 'calendar_year', 'calendar_month')
ORDER BY COLUMN_NAME;

SELECT INDEX_NAME, COLUMN_NAME, NON_UNIQUE
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'substitution_late'
  AND INDEX_NAME = 'uk_substitution_late_employee_month'
ORDER BY SEQ_IN_INDEX;
