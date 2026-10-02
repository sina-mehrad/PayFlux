CREATE TABLE payments
(
    id                     UUID PRIMARY KEY,
    source_account_id      VARCHAR(255)             NOT NULL,
    destination_account_id VARCHAR(255)             NOT NULL,
    amount                 NUMERIC                  NOT NULL CHECK (amount > 0),
    currency               VARCHAR(3)               NOT NULL,
    idempotency_key        VARCHAR(255)             NOT NULL UNIQUE,
    created_at             TIMESTAMP WITH TIME ZONE NOT NULL,
    status                 VARCHAR(50)              NOT NULL
);