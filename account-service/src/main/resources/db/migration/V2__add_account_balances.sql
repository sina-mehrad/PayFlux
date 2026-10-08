ALTER TABLE account_supported_currencies
    ADD COLUMN available_amount NUMERIC(19, 4) NOT NULL DEFAULT 0,
    ADD COLUMN reserved_amount  NUMERIC(19, 4) NOT NULL DEFAULT 0;

ALTER TABLE account_supported_currencies
    ADD CONSTRAINT chk_account_available_amount_non_negative
        CHECK (account_supported_currencies.available_amount >= 0),
    ADD CONSTRAINT chk_account_reserved_amount_non_negative
        CHECK (account_supported_currencies.reserved_amount >= 0);