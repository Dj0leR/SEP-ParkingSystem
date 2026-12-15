package sep.lab.bank.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true, length = 50)
    private String accountNumber;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal balance;

    @Column(name = "reserved_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal reservedAmount = BigDecimal.ZERO;

    @Column(nullable = false, length = 3)
    private String currency = "RSD";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected Account() {}

    public Long getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getBalance() { return balance; }
    public BigDecimal getReservedAmount() { return reservedAmount; }
    public String getCurrency() { return currency; }

    public BigDecimal getAvailableBalance() {
        return balance.subtract(reservedAmount);
    }

    public void reserveFunds(BigDecimal amount) {
        this.reservedAmount = this.reservedAmount.add(amount);
    }
}
