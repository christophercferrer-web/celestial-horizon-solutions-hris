-- Add the school year to the academic records that are captured per school year.
--
-- Grades, attendance, character traits and quarterly remarks were previously only
-- identified by level, section and quarter, so records from different school years
-- were indistinguishable. Each row now carries the school year it belongs to.
--
-- school_year holds the full academic year, e.g. "2026-2027", matching the value
-- already used by students.school_year and the System Configuration screen.
--
-- InitialGrade is intentionally absent: it is a read-only projection built from
-- the grades table, so it inherits the school year from the underlying rows.
--
-- The column is added as NOT NULL DEFAULT '2026-2027', and existing rows are
-- backfilled unconditionally further down. The backfill matters because this
-- project runs with spring.jpa.hibernate.ddl-auto=update, so the column may
-- already exist as a plain nullable column by the time this script runs; in that
-- case the ALTER is skipped and the backfill is the only thing that tags the
-- existing rows.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

-- MySQL does not support ADD COLUMN IF NOT EXISTS, so each column is added only
-- when it is genuinely absent. This keeps the script safely rerunnable.

-- ===== grades =====
SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'grades' AND COLUMN_NAME = 'school_year'
);
SET @add_col_sql = IF(
    @col_exists = 0,
    'ALTER TABLE grades ADD COLUMN school_year VARCHAR(20) NOT NULL DEFAULT ''2026-2027'' AFTER quarter',
    'DO 0'
);
PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

-- ===== student_attendance =====
SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'student_attendance' AND COLUMN_NAME = 'school_year'
);
SET @add_col_sql = IF(
    @col_exists = 0,
    'ALTER TABLE student_attendance ADD COLUMN school_year VARCHAR(20) NOT NULL DEFAULT ''2026-2027'' AFTER quarter',
    'DO 0'
);
PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

-- ===== traits =====
SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'traits' AND COLUMN_NAME = 'school_year'
);
SET @add_col_sql = IF(
    @col_exists = 0,
    'ALTER TABLE traits ADD COLUMN school_year VARCHAR(20) NOT NULL DEFAULT ''2026-2027'' AFTER quarter',
    'DO 0'
);
PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

-- ===== remarks =====
SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'remarks' AND COLUMN_NAME = 'school_year'
);
SET @add_col_sql = IF(
    @col_exists = 0,
    'ALTER TABLE remarks ADD COLUMN school_year VARCHAR(20) NOT NULL DEFAULT ''2026-2027'' AFTER quarter',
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

UPDATE grades SET school_year = '2026-2027' WHERE school_year IS NULL OR school_year = '';
UPDATE student_attendance SET school_year = '2026-2027' WHERE school_year IS NULL OR school_year = '';
UPDATE traits SET school_year = '2026-2027' WHERE school_year IS NULL OR school_year = '';
UPDATE remarks SET school_year = '2026-2027' WHERE school_year IS NULL OR school_year = '';

-- ===== Apply the default and NOT NULL to a pre-existing column =====
--
-- Only needed when the column was created by Hibernate rather than by the ALTER
-- above. Skipped when the default is already in place, so this stays rerunnable.
-- Safe to run after the backfill because no NULL values remain.

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'grades'
      AND COLUMN_NAME = 'school_year' AND COLUMN_DEFAULT IS NULL
);
SET @add_col_sql = IF(
    @col_exists > 0,
    'ALTER TABLE grades MODIFY COLUMN school_year VARCHAR(20) NOT NULL DEFAULT ''2026-2027''',
    'DO 0'
);
PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'student_attendance'
      AND COLUMN_NAME = 'school_year' AND COLUMN_DEFAULT IS NULL
);
SET @add_col_sql = IF(
    @col_exists > 0,
    'ALTER TABLE student_attendance MODIFY COLUMN school_year VARCHAR(20) NOT NULL DEFAULT ''2026-2027''',
    'DO 0'
);
PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'traits'
      AND COLUMN_NAME = 'school_year' AND COLUMN_DEFAULT IS NULL
);
SET @add_col_sql = IF(
    @col_exists > 0,
    'ALTER TABLE traits MODIFY COLUMN school_year VARCHAR(20) NOT NULL DEFAULT ''2026-2027''',
    'DO 0'
);
PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'remarks'
      AND COLUMN_NAME = 'school_year' AND COLUMN_DEFAULT IS NULL
);
SET @add_col_sql = IF(
    @col_exists > 0,
    'ALTER TABLE remarks MODIFY COLUMN school_year VARCHAR(20) NOT NULL DEFAULT ''2026-2027''',
    'DO 0'
);
PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

-- ===== Confirm the result =====
SELECT 'grades' AS table_name, school_year, COUNT(*) AS rows_total FROM grades GROUP BY school_year
UNION ALL
SELECT 'student_attendance', school_year, COUNT(*) FROM student_attendance GROUP BY school_year
UNION ALL
SELECT 'traits', school_year, COUNT(*) FROM traits GROUP BY school_year
UNION ALL
SELECT 'remarks', school_year, COUNT(*) FROM remarks GROUP BY school_year
ORDER BY table_name, school_year;
