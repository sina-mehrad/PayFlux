CREATE TABLE accounts
(
    id     VARCHAR(255) PRIMARY KEY,
    status VARCHAR(20) NOT NULL
);

CREATE TABLE account_supported_currencies
(
    account_id VARCHAR(255) NOT NULL,
    currency   VARCHAR(3)   NOT NULL,

    CONSTRAINT pk_account_supported_currencies PRIMARY KEY (account_id, currency),

    CONSTRAINT fk_account_supported_currencies_account FOREIGN KEY (account_id) REFERENCES accounts (id) ON DELETE CASCADE
);