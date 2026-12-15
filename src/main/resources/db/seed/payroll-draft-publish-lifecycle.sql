-- Add the payroll draft/publish lifecycle.
--
-- Splitting the payroll run into "Create Payroll" and "Generate Payslip" needs to
-- record when a run was drafted versus released to employees:
--
--   * published_at is NULL while the row is a draft awaiting review.
--   * publishing stamps the timestamp, which is what makes the payslip visible.
--
-- Existing rows were already released when created, so they are backfilled to the
-- current time to preserve their visibility for employees. New rows are inserted
-- with a NULL published_at and only get one when explicitly published.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

-- MySQL does not support ADD COLUMN IF NOT EXISTS, so the column is added only when
-- it is genuinely absent. This keeps the script safely rerunnable.
SET @col_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'payroll'
      AND COLUMN_NAME = 'published_at'
);

SET @add_col_sql = IF(
    @col_exists = 0,
    'ALTER TABLE payroll ADD COLUMN published_at DATETIME NULL AFTER status',
    'DO 0'
);

PREPARE add_col_stmt FROM @add_col_sql;
EXECUTE add_col_stmt;
DEALLOCATE PREPARE add_col_stmt;

-- Backfill previously released rows. Guarded so a rerun does not restamp them.
UPDATE payroll
SET published_at = NOW()
WHERE published_at IS NULL
  AND status <> 'Draft';

-- Confirm the result: every non-draft row released, drafts left NULL.
SELECT status,
       COUNT(*) AS rows_total,
       SUM(published_at IS NULL) AS still_draft
FROM payroll
GROUP BY status;
