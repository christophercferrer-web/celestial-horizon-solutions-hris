-- Add the StudentFee section snapshot and populate it from the matching Student.
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

ALTER TABLE student_fees
    ADD COLUMN IF NOT EXISTS section VARCHAR(255) NULL;

UPDATE student_fees AS fee
INNER JOIN students AS student ON student.lrn = fee.lrn
SET fee.section = student.section
WHERE NOT (fee.section <=> student.section);