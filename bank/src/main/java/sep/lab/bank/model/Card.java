package sep.lab.bank.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "cards")
public class Card {

    private static final DateTimeFormatter EXPIRY_FORMAT = DateTimeFormatter.ofPattern("MM/yy");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 19)
    private String pan;

    @Column(name = "security_code", nullable = false, length = 4)
    private String securityCode;

    @Column(name = "card_holder_name", nullable = false, length = 100)
    private String cardHolderName;

    @Column(name = "expiry_date", nullable = false, length = 5)
    private String expiryDate; // MM/YY format

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected Card() {}

    public Long getId() { return id; }
    public String getPan() { return pan; }
    public String getSecurityCode() { return securityCode; }
    public String getCardHolderName() { return cardHolderName; }
    public String getExpiryDate() { return expiryDate; }
    public Account getAccount() { return account; }
    public boolean isActive() { return active; }

    public boolean isExpired() {
        YearMonth expiry = YearMonth.parse(expiryDate, EXPIRY_FORMAT);
        return YearMonth.now().isAfter(expiry);
    }

    public String getCardType() {
        if (pan.startsWith("4")) return "VISA";
        if (pan.startsWith("5")) return "MASTERCARD";
        if (pan.startsWith("3")) return "AMEX";
        return "UNKNOWN";
    }
}
