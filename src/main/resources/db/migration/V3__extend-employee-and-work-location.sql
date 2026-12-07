ALTER TABLE employee
    ADD COLUMN job_title VARCHAR(255),
    ADD COLUMN department VARCHAR(255);

CREATE UNIQUE INDEX uk_work_location_name_ci
    ON work_location (LOWER(name));