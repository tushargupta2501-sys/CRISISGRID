
-- ============================================================
-- CRISISGRID
-- V3: Link Staff Accounts to Responders and Hospitals
-- ============================================================

-- ------------------------------------------------------------
-- 1. LINK RESPONDER RECORDS TO USER ACCOUNTS
-- ------------------------------------------------------------

ALTER TABLE responders
    ADD COLUMN user_account_id UUID;

ALTER TABLE responders
    ADD CONSTRAINT responders_user_account_id_unique
        UNIQUE (user_account_id);

ALTER TABLE responders
    ADD CONSTRAINT responders_user_account_id_fk
        FOREIGN KEY (user_account_id)
            REFERENCES user_accounts (id);


-- ------------------------------------------------------------
-- 2. LINK HOSPITAL RECORDS TO USER ACCOUNTS
-- ------------------------------------------------------------

ALTER TABLE hospitals
    ADD COLUMN user_account_id UUID;

ALTER TABLE hospitals
    ADD CONSTRAINT hospitals_user_account_id_unique
        UNIQUE (user_account_id);

ALTER TABLE hospitals
    ADD CONSTRAINT hospitals_user_account_id_fk
        FOREIGN KEY (user_account_id)
            REFERENCES user_accounts (id);
