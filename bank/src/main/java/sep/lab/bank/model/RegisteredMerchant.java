package sep.lab.bank.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "registered_merchants")
public class RegisteredMerchant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "merchant_id", nullable = false, unique = true, length = 100)
    private String merchantId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected RegisteredMerchant() {}

    public Long getId() { return id; }
    public String getMerchantId() { return merchantId; }
    public String getName() { return name; }
    public boolean isActive() { return active; }
}
