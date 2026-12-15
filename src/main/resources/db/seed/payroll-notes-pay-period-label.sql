-- Remove the status phrase from payroll notes so the Pay Period field reads cleanly.
--
-- Payroll notes double as the pay period label shown in the batch header. Runs
-- written while the draft/publish split was being introduced were prefixed with
-- "Draft payslip - awaiting release", which surfaced in the UI as:
--   "Draft payslip - awaiting release - Second Half of the Month, Week 40"
-- Draft versus published is already tracked in payroll.status, so the phrase in
-- notes carried no information. New rows store the bare label.
--
-- The application also strips these prefixes when reading, so this script is a
-- data cleanup rather than a requirement for the display to be correct.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

UPDATE payroll
SET notes = TRIM(SUBSTRING(notes, CHAR_LENGTH('Draft payslip - awaiting release') + 1))
WHERE notes LIKE 'Draft payslip - awaiting release%'
  AND CHAR_LENGTH(notes) > CHAR_LENGTH('Draft payslip - awaiting release');

-- Drop the leading separator left behind by the prefix.
UPDATE payroll
SET notes = TRIM(SUBSTRING(notes, 2))
WHERE notes LIKE '-%'
  AND notes NOT LIKE '- -%';

-- Confirm the result: notes should now be the bare pay period label.
SELECT notes, COUNT(*) AS rows_affected
FROM payroll
WHERE notes IS NOT NULL AND notes <> ''
GROUP BY notes;
