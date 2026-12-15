package sep.parking.psp.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(name = "merchant_order_id", nullable = false, length = 100)
    private String merchantOrderId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionStatus status;

    @Column(name = "payment_method", length = 20)
    private String paymentMethod;

    @Column(nullable = false, unique = true, length = 100)
    private String stan;

    @Column(name = "psp_timestamp", nullable = false)
    private OffsetDateTime pspTimestamp;

    @Column(name = "bank_payment_id", length = 100)
    private String bankPaymentId;

    @Column(name = "bank_payment_url", length = 500)
    private String bankPaymentUrl;

    @Column(name = "global_transaction_id", length = 100)
    private String globalTransactionId;

    @Column(name = "acquirer_timestamp")
    private OffsetDateTime acquirerTimestamp;

    @Column(name = "success_url", length = 500)
    private String successUrl;

    @Column(name = "failed_url", length = 500)
    private String failedUrl;

    @Column(name = "error_url", length = 500)
    private String errorUrl;

    @Column(name = "merchant_notified", nullable = false)
    private boolean merchantNotified = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected Transaction() {}

    public Transaction(Merchant merchant, String merchantOrderId, BigDecimal amount,
                       String currency, String stan, OffsetDateTime pspTimestamp,
                       String successUrl, String failedUrl, String errorUrl) {
        this.merchant = merchant;
        this.merchantOrderId = merchantOrderId;
        this.amount = amount;
        this.currency = currency;
        this.status = TransactionStatus.CREATED;
        this.stan = stan;
        this.pspTimestamp = pspTimestamp;
        this.successUrl = successUrl;
        this.failedUrl = failedUrl;
        this.errorUrl = errorUrl;
    }

    public Long getId() { return id; }
    public Merchant getMerchant() { return merchant; }
    public String getMerchantOrderId() { return merchantOrderId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public TransactionStatus getStatus() { return status; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getStan() { return stan; }
    public OffsetDateTime getPspTimestamp() { return pspTimestamp; }
    public String getBankPaymentId() { return bankPaymentId; }
    public String getBankPaymentUrl() { return bankPaymentUrl; }
    public String getGlobalTransactionId() { return globalTransactionId; }
    public OffsetDateTime getAcquirerTimestamp() { return acquirerTimestamp; }
    public String getSuccessUrl() { return successUrl; }
    public String getFailedUrl() { return failedUrl; }
    public String getErrorUrl() { return errorUrl; }
    public boolean isMerchantNotified() { return merchantNotified; }

    public void setStatus(TransactionStatus status) { this.status = status; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setBankPaymentId(String bankPaymentId) { this.bankPaymentId = bankPaymentId; }
    public void setBankPaymentUrl(String bankPaymentUrl) { this.bankPaymentUrl = bankPaymentUrl; }
    public void setGlobalTransactionId(String globalTransactionId) { this.globalTransactionId = globalTransactionId; }
    public void setAcquirerTimestamp(OffsetDateTime acquirerTimestamp) { this.acquirerTimestamp = acquirerTimestamp; }
    public void setMerchantNotified(boolean merchantNotified) { this.merchantNotified = merchantNotified; }
}
