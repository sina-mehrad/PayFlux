CREATE TABLE funds_reservations
(
    id                UUID PRIMARY KEY,
    account_id        VARCHAR(255)   NOT NULL,
    payment_reference VARCHAR(255)   NOT NULL,
    currency          VARCHAR(3)     NOT NUll,
    amount            NUMERIC(19, 4) NOT NULL,
    status            VARCHAR(20)    NOT NULL,

    CONSTRAINT uk_funds_reservations_payment_reference UNIQUE (payment_reference),

    CONSTRAINT fk_funds_reservations_account_id FOREIGN KEY (account_id) REFERENCES accounts (id),

    CONSTRAINT chk_funds_reservations_amount_positive CHECK (amount > 0)
);