-- A generic task is planned under an activity with no one it is for: a
-- workshop, a delivery of supplies, an assembly. Its evidence is whatever the
-- activity's measurement unit asks for, and it has no beneficiary.
ALTER TABLE tasks DROP CONSTRAINT tasks_kind_check;
ALTER TABLE tasks ADD CONSTRAINT tasks_kind_check CHECK (kind IN ('BENEFICIARY_FOLLOW_UP', 'GENERIC'));
