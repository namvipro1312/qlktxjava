-- Run once on an existing Java MySQL database created from the older schema_mysql.sql.
-- Preserves the old one-to-one reading link by moving it onto service_usages first.
ALTER TABLE service_usages
  ADD COLUMN utility_reading_id BIGINT UNSIGNED NULL AFTER contract_id;

UPDATE service_usages su
JOIN utility_readings ur ON ur.service_usage_id = su.id
SET su.utility_reading_id = ur.id
WHERE su.utility_reading_id IS NULL;

ALTER TABLE service_usages
  ADD KEY idx_service_usage_utility_reading (utility_reading_id),
  ADD CONSTRAINT fk_service_usage_reading FOREIGN KEY (utility_reading_id)
    REFERENCES utility_readings(id) ON DELETE SET NULL;

ALTER TABLE utility_readings
  DROP FOREIGN KEY fk_utility_reading_usage,
  DROP INDEX uq_utility_usage,
  DROP COLUMN service_usage_id;
