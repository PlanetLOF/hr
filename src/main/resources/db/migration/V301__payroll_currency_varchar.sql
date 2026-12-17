-- Align currency columns with the JPA mapping (varchar, not bpchar).
ALTER TABLE payroll.compensation ALTER COLUMN currency TYPE VARCHAR(3);
ALTER TABLE payroll.payslip ALTER COLUMN currency TYPE VARCHAR(3);
