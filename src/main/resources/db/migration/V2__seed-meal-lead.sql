INSERT INTO app_user (
    id,
    employee_id,
    work_location_id,
    login,
    password_hash,
    role,
    is_active,
    must_change_password,
    created_at,
    updated_at
)
VALUES (
           '55d975b5-7cfc-4e59-ab00-eb31f00702c6',
           NULL,
           NULL,
           'meal_leader',
           '$2a$12$HHYi9BPi4w9NP5UX3lWrD.lBavq/nMD/mFJaXI.wY5E60pfCYbZ2a',
           'MEAL_LEADER',
           TRUE,
           FALSE,
           CURRENT_TIMESTAMP,
           CURRENT_TIMESTAMP
       );