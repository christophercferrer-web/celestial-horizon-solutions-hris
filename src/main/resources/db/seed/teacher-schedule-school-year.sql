-- Add the school year to teacher schedules.
--
-- A schedule is a recurring weekly pattern (day, start time, subject, level,
-- section) rather than a dated event, so created_date only records when the row
-- was typed in. That cannot say which academic year the timetable was built for,
-- which meant a schedule list kept across year boundaries showed both years
-- mixed together with no way to separate them.
--
-- school_year holds the full academic year, e.g. "2026-2027", matching the value
-- already used by grades, attendance, traits, remarks and customer statements.
-- Existing rows are backfilled to the current school year, which is what they all
-- were recorded in before this column existed.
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
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'teacher_schedule' AND COLUMN_NAME = 'school_year'
);
SET @add_col_sql = IF(
    @col_exists = 0,
    'ALTER TABLE teacher_schedule ADD COLUMN school_year VARCHAR(20) NOT NULL DEFAULT ''2026-2027'' AFTER section',
    'DO 0'
);
PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

-- ===== Backfill =====
--
-- The ALTER above only runs when the column is genuinely absent. On a database
-- where Hibernate (spring.jpa.hibernate.ddl-auto=update) has already added
-- school_year as a plain nullable column, the ALTER is skipped and every existing
-- row is left NULL. The backfill therefore has to run unconditionally rather than
-- relying on the ADD COLUMN default.

UPDATE teacher_schedule SET school_year = '2026-2027' WHERE school_year IS NULL OR school_year = '';

-- ===== Apply the default and NOT NULL to a pre-existing column =====
--
-- Only needed when the column was created by Hibernate rather than by the ALTER
-- above. Skipped when the default is already in place, so this stays rerunnable.
-- Safe to run after the backfill because no NULL values remain.

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'teacher_schedule'
      AND COLUMN_NAME = 'school_year' AND COLUMN_DEFAULT IS NULL
);
SET @add_col_sql = IF(
    @col_exists > 0,
    'ALTER TABLE teacher_schedule MODIFY COLUMN school_year VARCHAR(20) NOT NULL DEFAULT ''2026-2027''',
    'DO 0'
);
PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

-- ===== Confirm the result =====
SELECT school_year, COUNT(*) AS rows_total
FROM teacher_schedule
GROUP BY school_year
ORDER BY school_year;