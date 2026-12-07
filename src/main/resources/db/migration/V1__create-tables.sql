-- =====================================================
-- WORK LOCATION
-- =====================================================

CREATE TABLE work_location (
                               id UUID PRIMARY KEY,
                               name VARCHAR(255) NOT NULL,
                               is_active BOOLEAN NOT NULL DEFAULT TRUE,
                               created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- =====================================================
-- EMPLOYEE
-- =====================================================

CREATE TABLE employee (
                          id UUID PRIMARY KEY,
                          name VARCHAR(255) NOT NULL,
                          external_id VARCHAR(255) NOT NULL UNIQUE,
                          is_active BOOLEAN NOT NULL DEFAULT TRUE,
                          created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- =====================================================
-- APP USER
-- =====================================================

CREATE TABLE app_user (
                          id UUID PRIMARY KEY,
                          employee_id UUID UNIQUE,
                          work_location_id UUID,
                          login VARCHAR(255) NOT NULL UNIQUE,
                          password_hash VARCHAR(255) NOT NULL,
                          role VARCHAR(30) NOT NULL,
                          is_active BOOLEAN NOT NULL DEFAULT TRUE,
                          must_change_password BOOLEAN NOT NULL DEFAULT TRUE,
                          created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT fk_user_employee
                              FOREIGN KEY (employee_id)
                                  REFERENCES employee (id),

                          CONSTRAINT fk_user_work_location
                              FOREIGN KEY (work_location_id)
                                  REFERENCES work_location (id),

                          CONSTRAINT ck_user_role
                              CHECK (role IN (
                                              'SEGMENT_CLERK',
                                              'MEAL_LEADER',
                                              'MANAGEMENT'
                                  )),

                          CONSTRAINT ck_segment_clerk_assignment
                              CHECK (
                                  role <> 'SEGMENT_CLERK'
                                      OR (
                                      employee_id IS NOT NULL
                                          AND work_location_id IS NOT NULL
                                      )
                                  )
);


-- =====================================================
-- AUTHORIZATION CODE
-- =====================================================

CREATE TABLE authorization_code (
                                    id UUID PRIMARY KEY,
                                    issued_by UUID NOT NULL,
                                    code_mac VARCHAR(64) NOT NULL UNIQUE,
                                    period_kind VARCHAR(20) NOT NULL,
                                    valid_from TIMESTAMPTZ NOT NULL,
                                    expires_at TIMESTAMPTZ NOT NULL,
                                    revoked_at TIMESTAMPTZ,
                                    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                    CONSTRAINT fk_authorization_code_issuer
                                        FOREIGN KEY (issued_by)
                                            REFERENCES app_user (id),

                                    CONSTRAINT ck_authorization_code_period
                                        CHECK (period_kind IN (
                                                               'DAILY',
                                                               'WEEKLY'
                                            )),

                                    CONSTRAINT ck_authorization_code_validity
                                        CHECK (expires_at > valid_from)
);


-- =====================================================
-- ORDERS
-- =====================================================

CREATE TABLE orders (
                        id UUID PRIMARY KEY,
                        requested_by UUID NOT NULL,
                        work_location_id UUID NOT NULL,
                        authorization_code_id UUID NOT NULL,
                        meal_date DATE NOT NULL,
                        meal_type VARCHAR(30) NOT NULL,
                        status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
                        submitted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        outside_window BOOLEAN,
                        reviewed_by UUID,
                        reviewed_at TIMESTAMPTZ,
                        review_reason VARCHAR(255),
                        forwarded_by UUID,
                        forwarded_at TIMESTAMPTZ,
                        forward_batch_id UUID,
                        location_name_snapshot VARCHAR(255) NOT NULL,
                        idempotency_key VARCHAR(128) NOT NULL,
                        request_fingerprint VARCHAR(64) NOT NULL,
                        version BIGINT NOT NULL DEFAULT 0,
                        created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                        CONSTRAINT fk_order_requested_by
                            FOREIGN KEY (requested_by)
                                REFERENCES app_user (id),

                        CONSTRAINT fk_order_work_location
                            FOREIGN KEY (work_location_id)
                                REFERENCES work_location (id),

                        CONSTRAINT fk_order_authorization_code
                            FOREIGN KEY (authorization_code_id)
                                REFERENCES authorization_code (id),

                        CONSTRAINT fk_order_reviewed_by
                            FOREIGN KEY (reviewed_by)
                                REFERENCES app_user (id),

                        CONSTRAINT fk_order_forwarded_by
                            FOREIGN KEY (forwarded_by)
                                REFERENCES app_user (id),

                        CONSTRAINT uq_order_idempotency
                            UNIQUE (requested_by, idempotency_key),

                        CONSTRAINT ck_order_meal_type
                            CHECK (meal_type IN (
                                                 'LUNCH',
                                                 'DINNER'
                                )),

                        CONSTRAINT ck_order_status
                            CHECK (status IN (
                                              'SUBMITTED',
                                              'APPROVED',
                                              'REJECTED',
                                              'FORWARDED'
                                )),

                        CONSTRAINT ck_order_version
                            CHECK (version >= 0),

                        CONSTRAINT ck_order_forwarding
                            CHECK (
                                status <> 'FORWARDED'
                                    OR (
                                    forwarded_by IS NOT NULL
                                        AND forwarded_at IS NOT NULL
                                        AND forward_batch_id IS NOT NULL
                                    )
                                )
);


-- =====================================================
-- ORDER ITEM
-- =====================================================

CREATE TABLE order_item (
                            id UUID PRIMARY KEY,
                            order_id UUID NOT NULL,
                            employee_id UUID NOT NULL,
                            employee_name_snapshot VARCHAR(255) NOT NULL,
                            requested_kind VARCHAR(20) NOT NULL,
                            effective_kind VARCHAR(20),
                            preparation VARCHAR(255),
                            special_status VARCHAR(30) NOT NULL,
                            item_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
                            reviewed_by UUID,
                            reviewed_at TIMESTAMPTZ,
                            review_reason VARCHAR(255),
                            superseded_by_item_id UUID,
                            created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            CONSTRAINT fk_order_item_order
                                FOREIGN KEY (order_id)
                                    REFERENCES orders (id),

                            CONSTRAINT fk_order_item_employee
                                FOREIGN KEY (employee_id)
                                    REFERENCES employee (id),

                            CONSTRAINT fk_order_item_reviewed_by
                                FOREIGN KEY (reviewed_by)
                                    REFERENCES app_user (id),

                            CONSTRAINT fk_order_item_superseded_by
                                FOREIGN KEY (superseded_by_item_id)
                                    REFERENCES order_item (id),

                            CONSTRAINT uq_order_item_employee
                                UNIQUE (order_id, employee_id),

                            CONSTRAINT ck_order_item_requested_kind
                                CHECK (requested_kind IN (
                                                          'STANDARD',
                                                          'SPECIAL'
                                    )),

                            CONSTRAINT ck_order_item_effective_kind
                                CHECK (effective_kind IN (
                                                          'STANDARD',
                                                          'SPECIAL'
                                    )),

                            CONSTRAINT ck_order_item_special_status
                                CHECK (special_status IN (
                                                          'NOT_REQUESTED',
                                                          'PENDING',
                                                          'APPROVED',
                                                          'REJECTED'
                                    )),

                            CONSTRAINT ck_order_item_status
                                CHECK (item_status IN (
                                                       'ACTIVE',
                                                       'SUPERSEDED',
                                                       'CANCELLED'
                                    )),

                            CONSTRAINT ck_order_item_superseded
                                CHECK (
                                    item_status <> 'SUPERSEDED'
                                        OR superseded_by_item_id IS NOT NULL
                                    )
);


-- =====================================================
-- INDEXES
-- =====================================================

CREATE INDEX idx_work_location_active
    ON work_location (is_active);

CREATE INDEX idx_employee_active
    ON employee (is_active);

CREATE INDEX idx_user_work_location
    ON app_user (work_location_id);

CREATE INDEX idx_user_role
    ON app_user (role);

CREATE INDEX idx_authorization_code_expires_at
    ON authorization_code (expires_at);

CREATE INDEX idx_authorization_code_issued_by
    ON authorization_code (issued_by);

CREATE INDEX idx_orders_meal_date_type_status_location
    ON orders (
               meal_date,
               meal_type,
               status,
               work_location_id
        );

CREATE INDEX idx_orders_work_location
    ON orders (work_location_id);

CREATE INDEX idx_orders_authorization_code
    ON orders (authorization_code_id);

CREATE INDEX idx_orders_forward_batch
    ON orders (forward_batch_id);

CREATE INDEX idx_order_item_employee_status
    ON order_item (employee_id, item_status);

CREATE INDEX idx_order_item_superseded_by
    ON order_item (superseded_by_item_id);