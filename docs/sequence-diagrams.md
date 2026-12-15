# Sequence Diagrams

## 1. Card Payment - Success

```mermaid
sequenceDiagram
    actor Buyer
    participant PS as Parking System
    participant PSP as PSP
    participant BANK as Bank

    Buyer->>PS: Selects zone, vehicle, duration
    PS->>PS: Calculates price, creates session (PENDING_PAYMENT)
    PS->>PSP: Initialize payment (MERCHANT_ID, AMOUNT, CURRENCY, ORDER_ID)
    PSP->>PSP: Validates merchant, creates transaction, generates STAN
    PSP-->>PS: paymentUrl

    Buyer->>PSP: Opens payment method selection page
    Buyer->>PSP: Selects "Card Payment"
    PSP->>BANK: Payment request [mTLS] (MERCHANT_ID, AMOUNT, STAN)
    BANK->>BANK: Validates PSP certificate and MERCHANT_ID
    BANK-->>PSP: PAYMENT_URL, PAYMENT_ID
    PSP-->>Buyer: Redirect to bank's PAYMENT_URL

    Buyer->>BANK: Opens card form (on bank's site)
    Buyer->>BANK: Enters PAN, CVV, name, expiry date
    BANK->>BANK: Luhn validation, card check, reserve funds
    BANK->>PSP: Callback [sync] (STAN, SUCCESS, GLOBAL_TRANSACTION_ID)
    PSP->>PSP: Updates transaction status to SUCCESS
    PSP-)PS: Async notification (ORDER_ID, SUCCESS)
    PS->>PS: Activates session (ACTIVE, sets start/end time)
    PSP-->>BANK: 200 OK
    BANK-->>Buyer: Redirect to PSP /return/{paymentId}

    Buyer->>PSP: GET /return/{paymentId}
    PSP-->>Buyer: Redirect to SUCCESS_URL
    Buyer->>PS: Sees payment success message
```

## 2. Card Payment - Failure

```mermaid
sequenceDiagram
    actor Buyer
    participant PS as Parking System
    participant PSP as PSP
    participant BANK as Bank

    Note over Buyer,BANK: Session created, buyer is on card form (on bank's site)

    Buyer->>BANK: Enters card data

    alt Luhn validation fails
        BANK-->>Buyer: Re-renders form with error
    else Invalid card or insufficient funds
        BANK->>PSP: Callback [sync] (STAN, FAILED)
        PSP->>PSP: Updates transaction status to FAILED
        PSP-)PS: Async notification (ORDER_ID, FAILED)
        PS->>PS: Cancels session (CANCELLED)
        PSP-->>BANK: 200 OK
        BANK-->>Buyer: Redirect to PSP /return/{paymentId}
        Buyer->>PSP: GET /return/{paymentId}
        PSP-->>Buyer: Redirect to FAILED_URL
        Buyer->>PS: Sees payment failed message
    end
```

## 3. Parking Session Lifecycle

```mermaid
stateDiagram-v2
    [*] --> PENDING_PAYMENT: User creates session
    PENDING_PAYMENT --> ACTIVE: Payment successful
    PENDING_PAYMENT --> CANCELLED: Payment failed or timeout (15 min)
    ACTIVE --> EXPIRED: Time elapsed
```
