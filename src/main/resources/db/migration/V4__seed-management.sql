CREATE EXTENSION IF NOT EXISTS pgcrypto;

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
) VALUES (
             gen_random_uuid(),
             NULL,
             NULL,
             'management',
             crypt('DromonGerencia@2026', gen_salt('bf', 12)),
             'MANAGEMENT',
             TRUE,
             FALSE,
             NOW(),
             NOW()
         );