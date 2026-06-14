-- =====================================================================
-- V4 — Order number sequence.
-- Order numbers need only be unique (not legally gapless like invoices),
-- so a plain Postgres sequence is ideal. Format: TG-ORD-<FY>-<6 digits>.
-- =====================================================================
CREATE SEQUENCE IF NOT EXISTS order_number_seq START 1;
