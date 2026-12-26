# PayFlux

PayFlux coordinates payment validation and funds reservation across two services built with **Java 25, Spring Boot 4.1.1 and PostgreSQL**. The payment service owns the payment lifecycle. The account service owns the balances.

The central problem is keeping balances correct when requests repeat or arrive at the same time. In the [local example](#try-a-payment), Alice starts with €500. A €100 payment leaves her with €400 available and €100 reserved. Replaying the same payment request leaves those balances unchanged.

**Current scope** — A successful validation ends at `FUNDS_RESERVED`. The recipient receives no money at this stage. A business rejection records `FAILED` and a reason. Provider execution, confirmation, release and recovery are [planned](#roadmap).

[Run locally](#run-locally) · [Try a payment](#try-a-payment) · [HTTP API](#http-api) · [Concurrency](#concurrency-and-transactions) · [Code guide](#code-guide)

## How it works

The two Maven modules run as separate Spring Boot applications. Each owns a PostgreSQL database and manages its schema with Flyway. The payment service calls the account service over HTTP using a [Spring HTTP interface](payment-service/src/main/java/io/payflux/payment/infrastructure/account/client/AccountHttpClient.java) backed by `RestClient`.

| Service | Port | Database | Responsibility |
| --- | --- | --- | --- |
| [payment-service](payment-service) | `8081` | `payflux` | Payment requests, state transitions, failure reasons and reservation references |
| [account-service](account-service) | `8082` | `payflux_account` | Account status, balances by currency and funds reservations |

```mermaid
sequenceDiagram
    participant C as Client
    participant P as Payment service
    participant A as Account service
    C->>P: Create payment with an idempotency key
    P-->>C: 201 Created, payment ID
    C->>P: Start validation
    P->>P: Save VALIDATING
    P->>A: Look up source and destination
    A-->>P: Account status and supported currencies
    alt Missing or inactive account, or unsupported currency
        P-->>C: 200 FAILED with a reason
    else Both accounts eligible
        P->>A: Reserve funds using the payment ID
        alt Reservation accepted
            A->>A: Record hold and update balance atomically
            A-->>P: Reservation ID
            P-->>C: 200 FUNDS_RESERVED with reference
        else Business rejection
            A-->>P: Rejection code
            P-->>C: 200 FAILED with a reason
        end
    end
```

Creation and validation are separate requests. Creating a payment stores it as `CREATED` without contacting the account service. During validation, both accounts must exist, be `ACTIVE` and support the requested currency. The account service checks the source again under a lock before moving money from available to reserved.

## Run locally

Use **JDK 25**, a local **PostgreSQL** server with its command-line tools, and **Maven 3.9.x** or the included Maven Wrapper. The examples use Bash or Zsh, `curl` and `jq`.

> [!IMPORTANT]
> Use fresh local databases, disposable credentials and synthetic account data. The APIs have no authentication. The commands below bind both services to the loopback interface and override the database credentials.

### 1. Build both services

```bash
git clone https://github.com/sina-mehrad/PayFlux.git
cd PayFlux
./mvnw --version
./mvnw -B -ntp clean package
```

Check that Maven reports Java 25. If the wrapper cannot download Maven, use an installed Maven 3.9.x with `mvn -B -ntp clean package`. On Windows, the wrapper is `mvnw.cmd`.

### 2. Create the databases

Run these commands once with a PostgreSQL administrator on the local server at `localhost:5432`. Choose a separate password for each application role when prompted.

```bash
createuser --pwprompt payflux_account_app
createdb --owner=payflux_account_app payflux_account
createuser --pwprompt payflux_payment_app
createdb --owner=payflux_payment_app payflux
```

Flyway applies the [account migrations](account-service/src/main/resources/db/migration) and [payment migrations](payment-service/src/main/resources/db/migration) when each service starts. Hibernate then validates the schema. No separate migration command is needed.

### 3. Start the services

Open two terminals in the repository root. Each command prompts for the corresponding database password.

**Terminal 1 — Account service**

```bash
(
  printf 'Password for payflux_account_app: '
  IFS= read -rs DB_PASSWORD
  printf '\n'
  export DB_PASSWORD
  export DB_USERNAME=payflux_account_app
  export DB_URL=jdbc:postgresql://localhost:5432/payflux_account
  SERVER_ADDRESS=127.0.0.1 java -jar account-service/target/account-service-1.0.0.jar
)
```

**Terminal 2 — Payment service**

```bash
(
  printf 'Password for payflux_payment_app: '
  IFS= read -rs DB_PASSWORD
  printf '\n'
  export DB_PASSWORD
  export DB_USERNAME=payflux_payment_app
  export DB_URL=jdbc:postgresql://localhost:5432/payflux
  export ACCOUNT_SERVICE_BASE_URL=http://127.0.0.1:8082
  SERVER_ADDRESS=127.0.0.1 java -jar payment-service/target/payment-service-1.0.0.jar
)
```

For a different environment, set `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` separately for each process. Only the payment service uses `ACCOUNT_SERVICE_BASE_URL`, which defaults to `http://localhost:8082`.

**Terminal 3 — Check service health**

```bash
curl -fsS http://127.0.0.1:8082/actuator/health | jq .status
curl -fsS http://127.0.0.1:8081/actuator/health | jq .status
```

Both should return `"UP"`. Keep this terminal open for the walkthrough.

<details>
<summary>Troubleshooting startup</summary>

- **Invalid release 25** — Set `JAVA_HOME` to a JDK 25 installation and check `./mvnw --version` again.
- **Database connection refused** — Check that PostgreSQL is listening on port 5432 and that each JDBC URL points to the correct database.
- **Password authentication failed** — Check the role and password directly with `psql -h localhost -U payflux_account_app -d payflux_account` or the corresponding payment credentials. Spring reads the environment variables at startup. The Flyway Maven plugin has separate settings.

</details>

## Try a payment

### Seed two accounts

The account API reads existing accounts. Insert these demo rows in the account database after its first startup. Running the seed again preserves existing balances.

```bash
psql -X -h localhost -U payflux_account_app -d payflux_account -v ON_ERROR_STOP=1 <<'SQL'
BEGIN;
INSERT INTO accounts (id, status)
VALUES ('demo-alice', 'ACTIVE'), ('demo-bob', 'ACTIVE')
ON CONFLICT (id) DO NOTHING;

INSERT INTO account_supported_currencies
    (account_id, currency, available_amount, reserved_amount)
VALUES ('demo-alice', 'EUR', 500.00, 0.00),
       ('demo-bob',   'EUR',   0.00, 0.00)
ON CONFLICT (account_id, currency) DO NOTHING;
COMMIT;
SQL
```

### Create a €100 payment

```bash
PAYMENTS=http://127.0.0.1:8081/api/payments
ACCOUNTS=http://127.0.0.1:8082/api/accounts
curl -fsS "$ACCOUNTS/demo-alice" | jq .

request='{
  "sourceAccountId": "demo-alice",
  "destinationAccountId": "demo-bob",
  "amount": 100.00,
  "currency": "EUR",
  "idempotencyKey": "demo-eur-001"
}'

payment=$(curl -fsS -H 'Content-Type: application/json' --data "$request" "$PAYMENTS")
PAYMENT_ID=$(printf '%s\n' "$payment" | jq -er .id)
printf '%s\n' "$payment" | jq '{id, status}'
```

The first request returns HTTP `201` and a new UUID with status `CREATED`. The idempotency key is a field in the JSON body. Keep it unchanged when retrying the same request.

### Validate and read the result

```bash
curl -fsS -X POST "$PAYMENTS/$PAYMENT_ID/validation" | jq .
curl -fsS "$PAYMENTS/$PAYMENT_ID" | jq '{status, failureReason, fundsReservationReference}'
```

On a fresh database, expect a result like this. The reservation UUID will vary.

```json
{
  "status": "FUNDS_RESERVED",
  "failureReason": null,
  "fundsReservationReference": "963bbc39-2361-4bdb-97cf-2049bcd04233"
}
```

### Replay the request and verify the hold

Submit the original creation request again. Expect `samePayment: true` and the current status, `FUNDS_RESERVED`. Validation is a separate, one-time state transition.

```bash
curl -fsS -H 'Content-Type: application/json' --data "$request" "$PAYMENTS" |
  jq --arg id "$PAYMENT_ID" '{samePayment: (.id == $id), status}'

psql -X -h localhost -U payflux_account_app -d payflux_account \
  -v ON_ERROR_STOP=1 -v payment_id="$PAYMENT_ID" <<'SQL'
SELECT account_id, available_amount, reserved_amount
FROM account_supported_currencies
WHERE currency = 'EUR' AND account_id IN ('demo-alice', 'demo-bob')
ORDER BY account_id;

SELECT id, payment_reference, amount, status
FROM funds_reservations
WHERE payment_reference = :'payment_id';
SQL
```

| Account | Available EUR | Reserved EUR |
| --- | ---: | ---: |
| `demo-alice` | 400.00 | 100.00 |
| `demo-bob` | 0.00 | 0.00 |

The second query should return one `RESERVED` row. Its `payment_reference` is the payment ID. Its `id` is the `fundsReservationReference` returned by the payment API.

## HTTP API

| Service | Method and path | Expected result |
| --- | --- | --- |
| Payment | `POST /api/payments` | `201` with the new or matching existing payment |
| Payment | `GET /api/payments/{id}` | `200` with the payment, or `404` |
| Payment | `POST /api/payments/{id}/validation` | `200` with the validation result, `404` for a missing payment, or `409` for a state or version conflict |
| Account | `GET /api/accounts/{id}` | `200` with ID, status and supported currencies, or `404` |
| Account | `POST /api/accounts/{accountId}/reservations` | `200` with a new or matching reservation, or `409` for a reservation conflict or rejected balance check |

Payments require distinct source and destination accounts and a positive amount. The currency codes are `EUR`, `USD` and `IRR`. The reservation endpoint accepts `paymentReference`, `currency` and `amount`. The payment service calls it automatically during validation.

### Failure cases to try

| Action | Expected behavior |
| --- | --- |
| Use the same source and destination | Creation returns `400`. |
| Change the amount while reusing `demo-eur-001` | Creation returns `409` for an idempotency conflict. |
| Validate the same reserved payment again | Validation returns `409` because only `CREATED` can enter validation. |
| Create a new payment for €600 with a fresh key, then validate it | Validation returns `200` with `FAILED` and `INSUFFICIENT_FUNDS`. No additional money is reserved. |

Check the payment's `status` even when validation returns HTTP `200`. A business rejection completes validation and records a [failure reason](payment-service/src/main/java/io/payflux/payment/domain/PaymentFailureReason.java). The [payment](payment-service/src/main/java/io/payflux/payment/infrastructure/web/error/PaymentExceptionHandler.java) and [account](account-service/src/main/java/io/payflux/account/infrastructure/web/error/AccountExceptionHandler.java) exception handlers use Spring `ProblemDetail` for mapped HTTP errors.

## Concurrency and transactions

| Situation | How PayFlux handles it |
| --- | --- |
| Two clients create a payment with the same key | A unique constraint and `INSERT … ON CONFLICT DO NOTHING` prevent a second insert. The service checks that the account IDs, amount and currency match the stored request. |
| Two requests validate the same payment | Hibernate checks the payment's `@Version`. A stale write fails with a concurrency conflict. |
| Two payments draw on the same account | The account service takes a `PESSIMISTIC_WRITE` lock on the account row before checking and changing the balance. |
| A reservation request is delivered twice | The account service enforces uniqueness on `payment_reference`. It returns the existing hold for a matching request and rejects conflicting details. |

Keep the amount's decimal scale consistent when retrying payment creation. The `Money` record uses `BigDecimal.equals`, so changing `100.00` to `100` can cause an idempotency conflict.

[TransactionalReserveFundsUseCase](account-service/src/main/java/io/payflux/account/infrastructure/transaction/TransactionalReserveFundsUseCase.java) wraps the reservation use case in a local transaction. The reservation insert and balance update commit or roll back together.

**What happens if the reply is lost?** The payment service saves `VALIDATING` before contacting the account service. A network failure can leave the payment in that state even if the account database committed the hold. A fresh payment key could create a second hold. The current implementation has no automatic recovery for this case.

## Code guide

Both modules use hexagonal architecture. Domain objects enforce business rules. Controllers invoke application use cases through inbound ports. Application services use outbound ports for persistence and HTTP calls, keeping Spring dependencies in the infrastructure layer.

| Where to start | What to look for |
| --- | --- |
| [Payment](payment-service/src/main/java/io/payflux/payment/domain/Payment.java) and [Money](payment-service/src/main/java/io/payflux/payment/domain/Money.java) | Valid state transitions and rules for payment amounts |
| [PaymentService](payment-service/src/main/java/io/payflux/payment/application/PaymentService.java) and [DefaultPaymentEligibility](payment-service/src/main/java/io/payflux/payment/application/policy/DefaultPaymentEligibility.java) | Creation, account checks and reservation outcomes |
| [PaymentController](payment-service/src/main/java/io/payflux/payment/infrastructure/web/PaymentController.java) and [PaymentWebMapper](payment-service/src/main/java/io/payflux/payment/infrastructure/web/mapper/PaymentWebMapper.java) | REST endpoints and MapStruct mappings between API and application types |
| [FundsReservationService](account-service/src/main/java/io/payflux/account/application/FundsReservationService.java) and [AccountBalance](account-service/src/main/java/io/payflux/account/domain/AccountBalance.java) | Duplicate reservation handling and balance arithmetic |
| [Payment repository](payment-service/src/main/java/io/payflux/payment/infrastructure/persistence/repository/JpaPaymentRepository.java) and [account repository](account-service/src/main/java/io/payflux/account/infrastructure/persistence/repository/JpaAccountRepository.java) | Atomic insertion and row locking |

## Roadmap

1. Distinguish account lookup failures from uncertain reservation outcomes and persist `UNKNOWN` when appropriate.
2. Expose reservation lookup by payment reference and recover interrupted payments against the original reference.
3. Confirm or release a hold based on the payment outcome.
4. Integrate a simulated payment provider and handle pending outcomes.

## License

PayFlux is licensed under the [Apache License, Version 2.0](LICENSE) (`Apache-2.0`).
