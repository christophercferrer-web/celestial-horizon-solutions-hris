-- Relabel the payroll withholding tax line item.
--
-- The deduction is now written as "Withholding Tax"; the "(PH TRAIN)" suffix was
-- dropped from the label. This updates the rows already stored so historical
-- payslips and the summary report show the same name as newly generated ones.
--
-- Safe to rerun against MySQL 8 after selecting the sms_db database.

UPDATE payroll_line_items
SET item_name = 'Withholding Tax'
WHERE item_name = 'Withholding Tax (PH TRAIN)';

-- Confirm no legacy label remains.
SELECT item_name, COUNT(*) AS rows_affected
FROM payroll_line_items
WHERE item_name LIKE 'Withholding Tax%'
GROUP BY item_name;
