# System Design - Online Parking System

## System Architecture

```mermaid
graph TB
    UI["Parking UI<br/>(React)"]
    PS["Parking System<br/>(Spring Boot)"]
    PSP["PSP<br/>(Spring Boot)"]
    BANK["Bank<br/>(Spring Boot)"]
    DB[("PostgreSQL")]

    UI -->|"HTTPS / JWT"| PS
    PS -->|"HTTPS"| PSP
    PSP -->|"HTTPS + mTLS"| BANK
    BANK -->|"HTTPS callback"| PSP
    PSP -->|"HTTPS async"| PS

    PS --- DB
    PSP --- DB
    BANK --- DB

    UI -.->|"browser redirect"| PSP
    PSP -.->|"browser redirect"| UI

    style UI fill:#4a90d9,color:#fff
    style PS fill:#27ae60,color:#fff
    style PSP fill:#e67e22,color:#fff
    style BANK fill:#c0392b,color:#fff
    style DB fill:#8e44ad,color:#fff
```

**Solid lines** = server-to-server API calls (HTTPS)
**Dashed lines** = browser redirects (user is redirected from Parking UI to PSP for payment, then back after completion)

## Roles

- **Buyer** - end user of the parking system who pays for parking
- **Seller (Parking System)** - web application for parking, has a bank account
- **PSP** - intermediary between seller and bank, processes payments
- **Acquirer Bank** - provides online payment, validates and processes card data

## Communication

| From | To | Protocol | Authentication |
|------|-----|----------|----------------|
| Parking UI | Parking Backend | HTTPS | JWT token |
| Parking | PSP | HTTPS | MERCHANT_ID + PASSWORD |
| PSP | Bank | HTTPS + mTLS | Client certificate |
| Bank | PSP | HTTPS | Callback URL |
| PSP | Parking | HTTPS | Async notification |

The buyer's browser only interacts with the Parking UI and PSP. The PSP proxies the bank's card form — the buyer never connects to the bank directly. All PSP-Bank communication happens server-to-server over mTLS.
