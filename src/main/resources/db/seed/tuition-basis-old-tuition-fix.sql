-- Supports the revert-aware tuition baseline.
--
-- A revert rewinds the fee table to just before the target update, so that
-- update and every later one stop describing the state in effect. These rows
-- are kept for the audit trail but are skipped when the forecast page resolves
-- the baseline it measures against.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

ALTER TABLE tuition_requests
    ADD COLUMN IF NOT EXISTS reverted_at DATETIME(6) NULL;

-- The forecast baseline is the newest row with reverted_at IS NULL, so any
-- existing rows need no backfill: they all predate this column and are
-- therefore still in effect.

-- Correct the base (old) tuition on the saved forecast basis record (id = 1)
-- from 39,778.28 to 36,250.00.
--
-- tuition-update.html pre-fills the "Old Tuition" field from the newest
-- tuition_requests row that has no applied_at, so this draft row is what the
-- forecast page shows. Old tuition is derived per student as
-- tuition receipts / student count, hence 36,250.00 x 395 students.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.
-- Only the unapplied draft is touched; already-applied rows are left alone
-- because tuition_fee_snapshot holds the pre-increase figures they produced.

SET @student_count = 395;
SET @old_tuition = 36250.00;
SET @tuition_receipts = @old_tuition * @student_count;
SET @new_tuition = 17601252.80 / @student_count;
SET @percent_increase = ((@new_tuition - @old_tuition) / @old_tuition) * 100;

UPDATE tuition_requests
SET old_tuition = @old_tuition,
    new_tuition = @new_tuition,
    percent_increase = @percent_increase
WHERE id = 1
  AND applied_at IS NULL;

-- Confirm the basis the forecast page will load.
SELECT id,
       old_tuition,
       student_count,
       total_expenses,
       new_tuition,
       percent_increase,
       applied_at
FROM tuition_requests
WHERE applied_at IS NULL
ORDER BY id DESC;