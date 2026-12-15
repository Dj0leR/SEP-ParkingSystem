package sep.parking.psp.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "merchants")
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "merchant_id", nullable = false, unique = true, length = 100)
    private String merchantId;

    @Column(name = "merchant_password", nullable = false, length = 255)
    private String merchantPassword;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "bank_merchant_id", nullable = false, length = 100)
    private String bankMerchantId;

    @Column(name = "success_url", length = 500)
    private String successUrl;

    @Column(name = "failed_url", length = 500)
    private String failedUrl;

    @Column(name = "error_url", length = 500)
    private String errorUrl;

    @Column(name = "callback_url", length = 500)
    private String callbackUrl;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected Merchant() {}

    public Long getId() { return id; }
    public String getMerchantId() { return merchantId; }
    public String getMerchantPassword() { return merchantPassword; }
    public String getName() { return name; }
    public String getBankMerchantId() { return bankMerchantId; }
    public String getSuccessUrl() { return successUrl; }
    public String getFailedUrl() { return failedUrl; }
    public String getErrorUrl() { return errorUrl; }
    public String getCallbackUrl() { return callbackUrl; }
    public boolean isActive() { return active; }
}
