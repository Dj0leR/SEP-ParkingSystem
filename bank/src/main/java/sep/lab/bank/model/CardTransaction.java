package sep.lab.bank.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "card_transactions")
public class CardTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_id", nullable = false, unique = true, length = 100)
    private String paymentId;

    @Column(name = "merchant_id", nullable = false, length = 100)
    private String merchantId;

    @Column(nullable = false, length = 100)
    private String stan;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CardTransactionStatus status;

    @Column(name = "payment_url", length = 500)
    private String paymentUrl;

    @Column(name = "global_transaction_id", unique = true, length = 100)
    private String globalTransactionId;

    @Column(name = "psp_timestamp")
    private OffsetDateTime pspTimestamp;

    @Column(name = "acquirer_timestamp")
    private OffsetDateTime acquirerTimestamp;

    @Column(name = "psp_callback_url", length = 500)
    private String pspCallbackUrl;

    @Column(name = "expires_at", nullable = false)
    private OffsetDateTime expiresAt;

    @Column(nullable = false)
    private boolean used = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id")
    private Card card;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected CardTransaction() {}

    public CardTransaction(String paymentId, String merchantId, String stan,
                           BigDecimal amount, String currency, String paymentUrl,
                           OffsetDateTime pspTimestamp, String pspCallbackUrl,
                           OffsetDateTime expiresAt) {
        this.paymentId = paymentId;
        this.merchantId = merchantId;
        this.stan = stan;
        this.amount = amount;
        this.currency = currency;
        this.status = CardTransactionStatus.CREATED;
        this.paymentUrl = paymentUrl;
        this.pspTimestamp = pspTimestamp;
        this.pspCallbackUrl = pspCallbackUrl;
        this.expiresAt = expiresAt;
    }

    public Long getId() { return id; }
    public String getPaymentId() { return paymentId; }
    public String getMerchantId() { return merchantId; }
    public String getStan() { return stan; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public CardTransactionStatus getStatus() { return status; }
    public String getPaymentUrl() { return paymentUrl; }
    public String getGlobalTransactionId() { return globalTransactionId; }
    public OffsetDateTime getPspTimestamp() { return pspTimestamp; }
    public OffsetDateTime getAcquirerTimestamp() { return acquirerTimestamp; }
    public String getPspCallbackUrl() { return pspCallbackUrl; }
    public OffsetDateTime getExpiresAt() { return expiresAt; }
    public boolean isUsed() { return used; }
    public Card getCard() { return card; }

    public boolean isExpired() {
        return OffsetDateTime.now().isAfter(expiresAt);
    }

    public void markUsed() { this.used = true; }

    public void setStatus(CardTransactionStatus status) { this.status = status; }
    public void setGlobalTransactionId(String globalTransactionId) { this.globalTransactionId = globalTransactionId; }
    public void setAcquirerTimestamp(OffsetDateTime acquirerTimestamp) { this.acquirerTimestamp = acquirerTimestamp; }
    public void setCard(Card card) { this.card = card; }
}
