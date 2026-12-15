-- Projected cash budget basis for fiscal year June 2026 to May 2027.
-- Run against the sms_db database after Hibernate has created tuition_requests.

SET @student_count = 395;
-- Base (old) tuition must land on exactly 36,250.00 per student, so the
-- projected tuition receipts below are 36,250.00 x 395 students.
SET @tuition_receipts = 14318750.00;
SET @total_expenses = 17601252.80;
SET @old_tuition = @tuition_receipts / @student_count;
SET @new_tuition = @total_expenses / @student_count;
SET @percent_increase = ((@new_tuition - @old_tuition) / @old_tuition) * 100;

INSERT INTO tuition_requests (
    old_tuition,
    student_count,
    salaries_wages,
    professional_fees,
    sss_premiums,
    phil_health,
    pag_ibig,
    retirement,
    rental,
    repairs_maintenance,
    security,
    insurance,
    electricity_water,
    communications,
    supplies,
    printing_cost,
    books_cost,
    misc_cost,
    cost_of_miscellaneous,
    taxes_licenses,
    subscriptions,
    transportation,
    representation,
    charitable_contribution,
    capital_expenditures,
    total_expenses,
    new_tuition,
    percent_increase,
    applied_at
)
SELECT
    @old_tuition,
    @student_count,
    7344160.00,
    196350.00,
    485400.00,
    118887.00,
    64800.00,
    106255.80,
    474000.00,
    185000.00,
    1200000.00,
    41700.00,
    1760000.00,
    80000.00,
    150000.00,
    12000.00,
    1700000.00,
    100000.00,
    2742700.00,
    250000.00,
    20000.00,
    20000.00,
    30000.00,
    20000.00,
    500000.00,
    @total_expenses,
    @new_tuition,
    @percent_increase,
    NULL
WHERE NOT EXISTS (
    SELECT 1
    FROM tuition_requests
    WHERE student_count = @student_count
      AND total_expenses = @total_expenses
      AND applied_at IS NULL
);
