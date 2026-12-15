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

    Buyer->>PSP: Opens card form (proxied from bank)
    Buyer->>PSP: Enters PAN, CVV, name, expiry date
    PSP->>BANK: Submits card data [mTLS]
    BANK->>BANK: Luhn validation, card check, reserve funds
    BANK-->>PSP: SUCCESS
    BANK->>PSP: Async callback (STAN, SUCCESS, GLOBAL_TRANSACTION_ID)
    PSP->>PS: Async notification (ORDER_ID, SUCCESS)
    PS->>PS: Activates session (ACTIVE, sets start/end time)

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

    Note over Buyer,BANK: Session created, buyer is on card form (on PSP)

    Buyer->>PSP: Enters card data
    PSP->>BANK: Submits card data [mTLS]

    alt Luhn validation fails
        BANK-->>PSP: Error (invalid card number)
        PSP-->>Buyer: Re-renders form with error
    else Invalid card or insufficient funds
        BANK-->>PSP: FAILED
        BANK->>PSP: Async callback (STAN, FAILED)
        PSP->>PS: Async notification (ORDER_ID, FAILED)
        PS->>PS: Cancels session (CANCELLED)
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
