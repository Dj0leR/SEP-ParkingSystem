# Data Model

## Parking Database

```mermaid
erDiagram
    users {
        BIGSERIAL id PK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR first_name
        VARCHAR last_name
    }

    vehicles {
        BIGSERIAL id PK
        BIGINT user_id FK
        VARCHAR license_plate
    }

    parking_zones {
        BIGSERIAL id PK
        VARCHAR name
        VARCHAR code UK
        DECIMAL price_per_hour
        VARCHAR currency
        INT min_duration_minutes
        INT max_duration_minutes
    }

    parking_sessions {
        BIGSERIAL id PK
        BIGINT user_id FK
        BIGINT vehicle_id FK
        BIGINT zone_id FK
        VARCHAR status
        INT duration_minutes
        DECIMAL total_price
        TIMESTAMPTZ start_time
        TIMESTAMPTZ end_time
        VARCHAR merchant_order_id UK
    }

    users ||--o{ vehicles : "owns"
    users ||--o{ parking_sessions : "creates"
    vehicles ||--o{ parking_sessions : "used in"
    parking_zones ||--o{ parking_sessions : "zone"
```

## PSP Database

```mermaid
erDiagram
    merchants {
        BIGSERIAL id PK
        VARCHAR merchant_id UK
        VARCHAR merchant_password
        VARCHAR name
        VARCHAR bank_merchant_id
    }

    transactions {
        BIGSERIAL id PK
        BIGINT merchant_id FK
        VARCHAR merchant_order_id
        DECIMAL amount
        VARCHAR currency
        VARCHAR status
        VARCHAR stan UK
        VARCHAR global_transaction_id
    }

    merchants ||--o{ transactions : "initiates"
```

## Bank Database

```mermaid
erDiagram
    accounts {
        BIGSERIAL id PK
        VARCHAR account_number UK
        DECIMAL balance
        DECIMAL reserved_amount
    }

    cards {
        BIGSERIAL id PK
        BIGINT account_id FK
        VARCHAR pan
        VARCHAR security_code
        VARCHAR card_holder_name
        VARCHAR expiry_date
    }

    card_transactions {
        BIGSERIAL id PK
        VARCHAR payment_id UK
        VARCHAR stan
        DECIMAL amount
        VARCHAR status
        VARCHAR global_transaction_id UK
        TIMESTAMPTZ expires_at
        BOOLEAN used
    }

    accounts ||--o{ cards : "has"
    cards ||--o{ card_transactions : "used in"
```

## Cross-Service References

Databases are independent - linked through shared identifiers:

| Field | Created by | Shared with | Purpose |
|-------|-----------|-------------|---------|
| `merchant_order_id` | Parking (UUID) | PSP | Links session to transaction |
| `stan` | PSP | Bank | Links PSP transaction to bank |
| `global_transaction_id` | Bank (UUID) | PSP, Parking | Traces transaction across all systems |
