
-- ============================================================
-- CRISISGRID
-- V2: User Accounts
-- ============================================================

CREATE TABLE user_accounts (
                               id UUID NOT NULL,
                               email VARCHAR(320) NOT NULL,
                               password_hash VARCHAR(255) NOT NULL,
                               role VARCHAR(32) NOT NULL,
                               enabled BOOLEAN NOT NULL,
                               created_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
                               updated_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,

                               CONSTRAINT user_accounts_pkey
                                   PRIMARY KEY (id),

                               CONSTRAINT user_accounts_email_unique
                                   UNIQUE (email),

                               CONSTRAINT user_accounts_role_check
                                   CHECK (role IN (
                                                   'ADMIN',
                                                   'OPERATOR',
                                                   'RESPONDER',
                                                   'HOSPITAL_STAFF'
                                       ))
);
